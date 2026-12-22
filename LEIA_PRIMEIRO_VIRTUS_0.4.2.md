# VIRTUS 0.4.2 — pacote de correção

Este é um pacote de substituição para o repositório `miguelmt00/virtus-android`.

## Correções de estrutura

- `build.gradle.kts` na raiz declara as versões dos plugins (`apply false`); não contém configuração Android do módulo.
- `app/build.gradle.kts` contém a configuração da aplicação Android e eleva a versão para `0.4.2` / `versionCode 6`.
- O código interativo é colocado dentro do source set realmente compilado: `app/src/main/java/.../ui/`.
- O calendário litúrgico é colocado no mesmo pacote Kotlin, no caminho usado pelo compilador.
- O manifesto aponta para o ícone adaptativo Android (`@mipmap/ic_launcher`).
- O workflow verifica os caminhos e a versão antes de compilar, para impedir que um APK antigo seja publicado como atualização.

## Como aplicar

1. Extraia o ZIP no computador.
2. Abra o repositório `miguelmt00/virtus-android` na branch `main`.
3. Use **Add file → Upload files**.
4. Arraste o conteúdo extraído, mantendo a estrutura de pastas. Quando o GitHub solicitar, confirme a substituição dos arquivos de mesmo caminho.
5. Faça um único commit na branch `main`.
6. Em **Actions**, abra `Build VIRTUS 0.4.2 APK`.
7. Só instale o artefato `VIRTUS-0.4.2-debug-apk` se o workflow terminar em verde e o passo `Verify real VIRTUS source paths and version` passar.

## Identificação

- `applicationId`: `br.com.virtus.app` (mantido para atualização do app instalado)
- `versionName`: `0.4.2`
- `versionCode`: `6`
- `namespace`: `br.com.projetopessoal.assistente`

## Limitação de validação

O pacote foi verificado estruturalmente. A compilação Android real deve ser confirmada pelo GitHub Actions; este ambiente não dispõe de Android SDK/Gradle para executar o `assembleDebug` localmente.
