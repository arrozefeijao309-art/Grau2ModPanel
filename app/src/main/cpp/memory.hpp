#pragma once
#include <cstdint>
#include <cstddef>
#include <sys/mman.h>
#include <unistd.h>
#include <cstdio>
#include <cstring>
#include <cstdlib>

namespace mem {
    inline bool read_mem(uintptr_t addr, void* out, size_t len) {
        __builtin_memcpy(out, reinterpret_cast<void*>(addr), len);
        return true;
    }

    inline bool write_mem(uintptr_t addr, const void* data, size_t len) {
        long page = sysconf(_SC_PAGESIZE);
        uintptr_t start = addr & ~(static_cast<uintptr_t>(page) - 1);
        size_t span = (addr - start) + len;
        if (mprotect(reinterpret_cast<void*>(start), span, PROT_READ | PROT_WRITE | PROT_EXEC) != 0) {
            return false;
        }
        __builtin_memcpy(reinterpret_cast<void*>(addr), data, len);
        __builtin___clear_cache(reinterpret_cast<char*>(start), reinterpret_cast<char*>(start + span));
        return true;
    }

    template<typename T>
    inline bool write(uintptr_t addr, T value) {
        return write_mem(addr, &value, sizeof(T));
    }

    inline uintptr_t get_module_base(const char* name) {
        FILE* fp = fopen("/proc/self/maps", "r");
        if (!fp) return 0;
        char line[512];
        uintptr_t base = 0;
        while (fgets(line, sizeof(line), fp)) {
            if (strstr(line, name)) {
                base = static_cast<uintptr_t>(strtoull(line, nullptr, 16));
                break;
            }
        }
        fclose(fp);
        return base;
    }
}
