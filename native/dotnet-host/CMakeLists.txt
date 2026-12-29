cmake_minimum_required(VERSION 3.22.1)
project(mobilearr_dotnet LANGUAGES C)

# Compile as a position-independent executable packaged as libmobilearr_dotnet.so
# inside jniLibs/arm64-v8a/ so Android SELinux W^X allows execve() from nativeLibraryDir.
add_executable(mobilearr_dotnet mobilearr_dotnet_host.c)

set_target_properties(mobilearr_dotnet PROPERTIES
    OUTPUT_NAME "mobilearr_dotnet"
    PREFIX "lib"
    SUFFIX ".so"
)

target_compile_options(mobilearr_dotnet PRIVATE -O2 -Wall -Wextra -fPIE)

# 16 KB ELF page alignment required for Android 15/16 (OnePlus Nord 5)
# while staying fully backward-compatible with Android 11 (Poco M2 Pro).
target_link_options(mobilearr_dotnet PRIVATE -pie -Wl,-z,max-page-size=16384 -Wl,-z,common-page-size=16384)
target_link_libraries(mobilearr_dotnet PRIVATE dl log)
