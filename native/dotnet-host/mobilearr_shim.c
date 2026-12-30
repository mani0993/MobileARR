/*
 * mobilearr_shim.c
 *
 * Minimal LD_PRELOAD path-redirect shim for MobileARR's Bionic ARM64 .NET processes.
 * Redirects:
 *   1. /data/data/com.termux/files/usr/etc/resolv.conf -> $MOBILEARR_RESOLV_CONF
 *      (eliminates Termux .NET runtime's DirectoryNotFoundException in NetworkInterface)
 *   2. .../ffprobe.so -> $MOBILEARR_FFPROBE (nativeLibraryDir/libffprobe.so)
 *      (Jellyfin's FfprobePathRegex strips the "lib" prefix when deriving ffprobe from libffmpeg.so)
 *
 * Compiled as libmobilearr_shim.so with 16 KB ELF page alignment.
 */

#define _GNU_SOURCE

#include <dlfcn.h>
#include <fcntl.h>
#include <stdarg.h>
#include <stddef.h>
#include <stdlib.h>
#include <string.h>
#include <sys/stat.h>
#include <unistd.h>

#if defined(__ANDROID_API__) && __ANDROID_API__ >= 28
#include <spawn.h>
#endif

static const char *TERMUX_RESOLV_CONF = "/data/data/com.termux/files/usr/etc/resolv.conf";
static const char *FFPROBE_SO_SUFFIX = "/ffprobe.so";
static const char *FFPROBE_SUFFIX = "/ffprobe";

static int ends_with(const char *str, size_t len, const char *suffix) {
    size_t suffix_len = strlen(suffix);
    return len >= suffix_len && strcmp(str + (len - suffix_len), suffix) == 0;
}

static const char *rewrite_path(const char *path) {
    if (!path || path[0] == '\0') {
        return path;
    }

    if (strcmp(path, TERMUX_RESOLV_CONF) == 0) {
        const char *resolv = getenv("MOBILEARR_RESOLV_CONF");
        if (resolv && resolv[0] != '\0') {
            return resolv;
        }
    }

    size_t len = strlen(path);
    if (strcmp(path, "ffprobe") == 0 ||
        ends_with(path, len, FFPROBE_SO_SUFFIX) ||
        ends_with(path, len, FFPROBE_SUFFIX)) {
        const char *ffprobe = getenv("MOBILEARR_FFPROBE");
        if (ffprobe && ffprobe[0] != '\0') {
            return ffprobe;
        }
    }

    return path;
}

static int needs_mode_arg(int flags) {
#ifdef O_TMPFILE
    return ((flags & O_CREAT) != 0) || ((flags & O_TMPFILE) == O_TMPFILE);
#else
    return (flags & O_CREAT) != 0;
#endif
}

int open(const char *path, int flags, ...) {
    typedef int (*open_fn)(const char *, int, ...);
    static open_fn real_open = NULL;
    if (!real_open) {
        real_open = (open_fn)dlsym(RTLD_NEXT, "open");
    }
    const char *target = rewrite_path(path);
    if (needs_mode_arg(flags)) {
        va_list ap;
        va_start(ap, flags);
        mode_t mode = (mode_t)va_arg(ap, int);
        va_end(ap);
        return real_open(target, flags, mode);
    }
    return real_open(target, flags);
}

int openat(int dirfd, const char *path, int flags, ...) {
    typedef int (*openat_fn)(int, const char *, int, ...);
    static openat_fn real_openat = NULL;
    if (!real_openat) {
        real_openat = (openat_fn)dlsym(RTLD_NEXT, "openat");
    }
    const char *target = rewrite_path(path);
    if (needs_mode_arg(flags)) {
        va_list ap;
        va_start(ap, flags);
        mode_t mode = (mode_t)va_arg(ap, int);
        va_end(ap);
        return real_openat(dirfd, target, flags, mode);
    }
    return real_openat(dirfd, target, flags);
}

int stat(const char *path, struct stat *buf) {
    typedef int (*stat_fn)(const char *, struct stat *);
    static stat_fn real_stat = NULL;
    if (!real_stat) {
        real_stat = (stat_fn)dlsym(RTLD_NEXT, "stat");
    }
    return real_stat(rewrite_path(path), buf);
}

int lstat(const char *path, struct stat *buf) {
    typedef int (*lstat_fn)(const char *, struct stat *);
    static lstat_fn real_lstat = NULL;
    if (!real_lstat) {
        real_lstat = (lstat_fn)dlsym(RTLD_NEXT, "lstat");
    }
    return real_lstat(rewrite_path(path), buf);
}

int fstatat(int dirfd, const char *path, struct stat *buf, int flags) {
    typedef int (*fstatat_fn)(int, const char *, struct stat *, int);
    static fstatat_fn real_fstatat = NULL;
    if (!real_fstatat) {
        real_fstatat = (fstatat_fn)dlsym(RTLD_NEXT, "fstatat");
    }
    return real_fstatat(dirfd, rewrite_path(path), buf, flags);
}

int access(const char *path, int mode) {
    typedef int (*access_fn)(const char *, int);
    static access_fn real_access = NULL;
    if (!real_access) {
        real_access = (access_fn)dlsym(RTLD_NEXT, "access");
    }
    return real_access(rewrite_path(path), mode);
}

int faccessat(int dirfd, const char *path, int mode, int flags) {
    typedef int (*faccessat_fn)(int, const char *, int, int);
    static faccessat_fn real_faccessat = NULL;
    if (!real_faccessat) {
        real_faccessat = (faccessat_fn)dlsym(RTLD_NEXT, "faccessat");
    }
    return real_faccessat(dirfd, rewrite_path(path), mode, flags);
}

int execv(const char *pathname, char *const argv[]) {
    typedef int (*execv_fn)(const char *, char *const[]);
    static execv_fn real_execv = NULL;
    if (!real_execv) {
        real_execv = (execv_fn)dlsym(RTLD_NEXT, "execv");
    }
    return real_execv(rewrite_path(pathname), argv);
}

int execvp(const char *file, char *const argv[]) {
    typedef int (*execvp_fn)(const char *, char *const[]);
    static execvp_fn real_execvp = NULL;
    if (!real_execvp) {
        real_execvp = (execvp_fn)dlsym(RTLD_NEXT, "execvp");
    }
    return real_execvp(rewrite_path(file), argv);
}

int execve(const char *pathname, char *const argv[], char *const envp[]) {
    typedef int (*execve_fn)(const char *, char *const[], char *const[]);
    static execve_fn real_execve = NULL;
    if (!real_execve) {
        real_execve = (execve_fn)dlsym(RTLD_NEXT, "execve");
    }
    return real_execve(rewrite_path(pathname), argv, envp);
}

#if defined(__ANDROID_API__) && __ANDROID_API__ >= 28
int posix_spawn(
    pid_t *pid,
    const char *path,
    const posix_spawn_file_actions_t *file_actions,
    const posix_spawnattr_t *attrp,
    char *const argv[],
    char *const envp[]) {
    typedef int (*posix_spawn_fn)(
        pid_t *,
        const char *,
        const posix_spawn_file_actions_t *,
        const posix_spawnattr_t *,
        char *const[],
        char *const[]);
    static posix_spawn_fn real_posix_spawn = NULL;
    if (!real_posix_spawn) {
        real_posix_spawn = (posix_spawn_fn)dlsym(RTLD_NEXT, "posix_spawn");
    }
    return real_posix_spawn(pid, rewrite_path(path), file_actions, attrp, argv, envp);
}

int posix_spawnp(
    pid_t *pid,
    const char *file,
    const posix_spawn_file_actions_t *file_actions,
    const posix_spawnattr_t *attrp,
    char *const argv[],
    char *const envp[]) {
    typedef int (*posix_spawnp_fn)(
        pid_t *,
        const char *,
        const posix_spawn_file_actions_t *,
        const posix_spawnattr_t *,
        char *const[],
        char *const[]);
    static posix_spawnp_fn real_posix_spawnp = NULL;
    if (!real_posix_spawnp) {
        real_posix_spawnp = (posix_spawnp_fn)dlsym(RTLD_NEXT, "posix_spawnp");
    }
    return real_posix_spawnp(pid, rewrite_path(file), file_actions, attrp, argv, envp);
}
#endif
