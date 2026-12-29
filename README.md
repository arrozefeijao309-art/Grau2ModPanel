# Grau2ModPanel

Painel Android (overlay) + módulo nativo (`libgrau2mod.so`) para injeção em jogo Unity/il2cpp (root).

## Funções
- Injetar dinheiro sujo
- Completar todas as missões
- Esticar tela (aspect/FOV scale)
- Trocar personagem: Mandraka / Flamenguista / Motoca Loko

## Importante (offsets)
Os offsets ficam em `app/src/main/cpp/hooks.hpp`. Eles precisam ser preenchidos com os valores reais do *Projeto Grau 2* (dump via Il2CppDumper + Ghidra/IDA). Sem offsets, o painel abre mas não altera o jogo.

## Build (GitHub Actions)
1. Crie um repositório no GitHub e envie esta pasta.
2. Vá em **Actions** > **Build APK** > **Run workflow**.
3. Baixe o artifact `Grau2ModPanel-debug-apk`.

## Build local (se tiver SDK/NDK)
```bash
gradle :app:assembleDebug
```

## Uso
1. Instale o APK no aparelho com root.
2. Abra o jogo.
3. Abra o painel, conceda permissão de overlay.
4. Toque em "Injetar no Jogo (root)".
5. Use os botões do overlay.

## Nota de injeção
O `Injector.kt` inclui o disparo via `su` e copia a `.so` para `/data/local/tmp`. Para injeção ptrace completa no processo, empacote um binário injector (ptrace/dlopen) e chame-o no lugar indicado no código.
