/*
 * mobilearr_dotnet_host.c
 *
 * Original lightweight .NET hostfxr launcher for Android Bionic ARM64.
 * Invoked by MobileARR's ServerSupervisorService as:
 *   libmobilearr_dotnet.so <path/to/App.dll> [app args...]
 *
 * Reads DOTNET_ROOT from the environment, loads libhostfxr.so via dlopen(),
 * initializes the framework-dependent runtime config for the target assembly,
 * and hands control to hostfxr_run_app() in the current isolated process.
 */

#include <dirent.h>
#include <dlfcn.h>
#include <errno.h>
#include <limits.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

typedef void *hostfxr_handle;

typedef int32_t (*hostfxr_initialize_for_dotnet_command_line_fn)(
    int argc,
    const char **argv,
    const void *parameters,
    hostfxr_handle *host_context_handle);

typedef int32_t (*hostfxr_run_app_fn)(const hostfxr_handle host_context_handle);
typedef int32_t (*hostfxr_close_fn)(const hostfxr_handle host_context_handle);

struct hostfxr_initialize_parameters {
    size_t size;
    const char *host_path;
    const char *dotnet_root;
};

static int find_hostfxr_path(const char *dotnet_root, char *out_path, size_t out_size) {
    int n = snprintf(out_path, out_size, "%s/host/fxr/libhostfxr.so", dotnet_root);
    if (n > 0 && (size_t)n < out_size) {
        FILE *f = fopen(out_path, "rb");
        if (f) {
            fclose(f);
            return 0;
        }
    }

    char fxr_dir_path[PATH_MAX];
    n = snprintf(fxr_dir_path, sizeof(fxr_dir_path), "%s/host/fxr", dotnet_root);
    if (n > 0 && (size_t)n < sizeof(fxr_dir_path)) {
        DIR *dir = opendir(fxr_dir_path);
        if (dir) {
            struct dirent *ent;
            while ((ent = readdir(dir)) != NULL) {
                if (ent->d_name[0] == '.') continue;
                int m = snprintf(out_path, out_size, "%s/%s/libhostfxr.so", fxr_dir_path, ent->d_name);
                if (m > 0 && (size_t)m < out_size) {
                    FILE *f = fopen(out_path, "rb");
                    if (f) {
                        fclose(f);
                        closedir(dir);
                        return 0;
                    }
                }
            }
            closedir(dir);
        }
    }

    n = snprintf(out_path, out_size, "%s/libhostfxr.so", dotnet_root);
    if (n > 0 && (size_t)n < out_size) {
        FILE *f = fopen(out_path, "rb");
        if (f) {
            fclose(f);
            return 0;
        }
    }
    return -1;
}

int main(int argc, char **argv) {
    if (argc < 2) {
        fprintf(stderr, "Usage: %s <app.dll> [args...]\n", argv[0]);
        return 2;
    }

    const char *dotnet_root = getenv("DOTNET_ROOT");
    if (!dotnet_root || dotnet_root[0] == '\0') {
        fprintf(stderr, "[mobilearr_dotnet] DOTNET_ROOT is not set.\n");
        return 3;
    }

    const char *override_fxr = getenv("MOBILEARR_HOSTFXR_PATH");
    char fxr_path[PATH_MAX];
    if (override_fxr && override_fxr[0] != '\0') {
        snprintf(fxr_path, sizeof(fxr_path), "%s", override_fxr);
    } else if (find_hostfxr_path(dotnet_root, fxr_path, sizeof(fxr_path)) != 0) {
        fprintf(stderr, "[mobilearr_dotnet] Could not locate libhostfxr.so under %s. "
                        "Set MOBILEARR_HOSTFXR_PATH if nested under host/fxr/<ver>/.\n", dotnet_root);
        return 4;
    }

    void *fxr = dlopen(fxr_path, RTLD_NOW | RTLD_GLOBAL);
    if (!fxr) {
        fprintf(stderr, "[mobilearr_dotnet] dlopen(%s) failed: %s\n", fxr_path, dlerror());
        return 5;
    }

    hostfxr_initialize_for_dotnet_command_line_fn init_fn =
        (hostfxr_initialize_for_dotnet_command_line_fn)dlsym(
            fxr, "hostfxr_initialize_for_dotnet_command_line");
    hostfxr_run_app_fn run_fn =
        (hostfxr_run_app_fn)dlsym(fxr, "hostfxr_run_app");
    hostfxr_close_fn close_fn =
        (hostfxr_close_fn)dlsym(fxr, "hostfxr_close");

    if (!init_fn || !run_fn || !close_fn) {
        fprintf(stderr, "[mobilearr_dotnet] Missing required hostfxr symbols in %s\n", fxr_path);
        return 6;
    }

    struct hostfxr_initialize_parameters params;
    params.size = sizeof(params);
    params.host_path = argv[0];
    params.dotnet_root = dotnet_root;

    hostfxr_handle handle = NULL;
    int32_t rc = init_fn(argc - 1, (const char **)(argv + 1), &params, &handle);
    if (rc != 0 || !handle) {
        fprintf(stderr, "[mobilearr_dotnet] hostfxr_initialize failed: 0x%x\n", rc);
        if (handle) close_fn(handle);
        return rc != 0 ? rc : 7;
    }

    int32_t exit_code = run_fn(handle);
    close_fn(handle);
    return exit_code;
}
