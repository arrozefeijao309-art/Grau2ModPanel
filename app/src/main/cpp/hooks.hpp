#pragma once
#include <cstdint>

namespace cfg {
    // Modulo alvo (Unity/il2cpp comum). Ajuste se o jogo usar lib nativa diferente.
    constexpr const char* GAME_MODULE = "libil2cpp.so";

    // Offsets (preencher com dump real do Projeto Grau 2)
    constexpr uintptr_t OFF_DIRTY_MONEY = 0x0;        // PlayerData/Wallet::dirtyMoney
    constexpr uintptr_t OFF_MISSION_MANAGER = 0x0;    // instancia/gerenciador de missoes
    constexpr uintptr_t OFF_MISSION_COMPLETE_FN = 0x0; // void CompleteAll()
    constexpr uintptr_t OFF_CAMERA_ASPECT = 0x0;      // Camera.aspect
    constexpr uintptr_t OFF_SET_CHARACTER_FN = 0x0;    // void SetCharacter(int)
    constexpr uintptr_t OFF_CHARACTER_ID = 0x0;        // campo de id do personagem

    // IDs de personagem (ajustar conforme o jogo)
    constexpr int CHAR_MANDRAKA = 101;
    constexpr int CHAR_FLAMENGUISTA = 102;
    constexpr int CHAR_MOTOCA_LOKO = 103;
}
