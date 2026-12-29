#include <jni.h>
#include <android/log.h>
#include <atomic>
#include "memory.hpp"
#include "hooks.hpp"

#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, "GRAU2MOD", __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, "GRAU2MOD", __VA_ARGS__)

static std::atomic<bool> g_ready{false};
static uintptr_t g_base = 0;

static bool ensure_base() {
    if (g_base) return true;
    g_base = mem::get_module_base(cfg::GAME_MODULE);
    if (!g_base) {
        LOGE("Modulo %s nao encontrado (injete dentro do processo do jogo)", cfg::GAME_MODULE);
        return false;
    }
    LOGI("Base %s = %p", cfg::GAME_MODULE, (void*)g_base);
    g_ready = true;
    return true;
}

extern "C" JNIEXPORT void JNICALL
Java_com_nyx_grau2mod_NativeBridge_setDirtyMoney(JNIEnv*, jobject, jint amount) {
    if (!ensure_base() || cfg::OFF_DIRTY_MONEY == 0) { LOGE("OFF_DIRTY_MONEY nao configurado"); return; }
    uintptr_t addr = g_base + cfg::OFF_DIRTY_MONEY;
    mem::write<int>(addr, static_cast<int>(amount));
    LOGI("Dirty money setado para %d", amount);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nyx_grau2mod_NativeBridge_completeAllMissions(JNIEnv*, jobject) {
    if (!ensure_base()) return;
    if (cfg::OFF_MISSION_COMPLETE_FN != 0) {
        using fn_t = void(*)(void*);
        auto fn = reinterpret_cast<fn_t>(g_base + cfg::OFF_MISSION_COMPLETE_FN);
        void* mgr = reinterpret_cast<void*>(g_base + cfg::OFF_MISSION_MANAGER);
        fn(mgr);
        LOGI("Missoes completadas via funcao");
        return;
    }
    LOGE("OFF_MISSION_COMPLETE_FN nao configurado");
}

extern "C" JNIEXPORT void JNICALL
Java_com_nyx_grau2mod_NativeBridge_setStretchScreen(JNIEnv*, jobject, jboolean enabled) {
    if (!ensure_base() || cfg::OFF_CAMERA_ASPECT == 0) { LOGE("OFF_CAMERA_ASPECT nao configurado"); return; }
    float aspect = enabled ? 1.333333f : 1.777778f;
    mem::write<float>(g_base + cfg::OFF_CAMERA_ASPECT, aspect);
    LOGI("Stretch %s", enabled ? "ON" : "OFF");
}

extern "C" JNIEXPORT void JNICALL
Java_com_nyx_grau2mod_NativeBridge_setAspectScale(JNIEnv*, jobject, jfloat scale) {
    if (!ensure_base() || cfg::OFF_CAMERA_ASPECT == 0) { LOGE("OFF_CAMERA_ASPECT nao configurado"); return; }
    float baseAspect = 1.777778f;
    mem::write<float>(g_base + cfg::OFF_CAMERA_ASPECT, baseAspect * static_cast<float>(scale));
    LOGI("Aspect scale %.2f", scale);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nyx_grau2mod_NativeBridge_setCharacter(JNIEnv*, jobject, jint id) {
    if (!ensure_base()) return;
    int target = 0;
    switch (id) {
        case 1: target = cfg::CHAR_MANDRAKA; break;
        case 2: target = cfg::CHAR_FLAMENGUISTA; break;
        case 3: target = cfg::CHAR_MOTOCA_LOKO; break;
        default: return;
    }

    if (cfg::OFF_SET_CHARACTER_FN != 0) {
        using fn_t = void(*)(int);
        auto fn = reinterpret_cast<fn_t>(g_base + cfg::OFF_SET_CHARACTER_FN);
        fn(target);
        LOGI("Personagem setado via funcao: %d", target);
    } else if (cfg::OFF_CHARACTER_ID != 0) {
        mem::write<int>(g_base + cfg::OFF_CHARACTER_ID, target);
        LOGI("Personagem setado via memoria: %d", target);
    } else {
        LOGE("Offsets de personagem nao configurados");
    }
}

__attribute__((constructor))
static void on_load() {
    LOGI("libgrau2mod carregada");
    ensure_base();
}
