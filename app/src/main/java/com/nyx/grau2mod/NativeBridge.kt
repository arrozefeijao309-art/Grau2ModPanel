package com.nyx.grau2mod

object NativeBridge {
    init {
        try {
            System.loadLibrary("grau2mod")
        } catch (_: Throwable) {
            // Biblioteca sera carregada no processo do jogo apos injecao.
        }
    }

    external fun setDirtyMoney(amount: Int)
    external fun completeAllMissions()
    external fun setStretchScreen(enabled: Boolean)
    external fun setAspectScale(scale: Float)
    external fun setCharacter(id: Int)
}
