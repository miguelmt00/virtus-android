# Auditoria dos conflitos — VIRTUS

## Resultado da leitura do repositório `miguelmt00/virtus-android`

Foi possível ler o repositório e os arquivos da branch `main`. A integração, porém, recusou gravações via API com HTTP 403 (`Resource not accessible by integration`), portanto nenhuma alteração foi aplicada diretamente pelo assistente.

## Causa da versão antiga no celular

1. `app/build.gradle.kts` ainda declara `versionCode = 1` e `versionName = "0.1.0"`.
2. O arquivo realmente compilado é `app/src/main/java/br/com/projetopessoal/assistente/ui/AssistantApp.kt`, que ainda é a tela visual antiga (aprox. 5,5 KB).
3. A tela interativa (aprox. 33 KB) foi enviada como `AssistantApp.kt` na raiz do repositório. Esse caminho não faz parte do source set do módulo Android e, por isso, o Gradle não o compila.
4. `LiturgicalCalendar.kt` também está na raiz, fora do source set Android.

## Conflito de Gradle

- O `build.gradle.kts` da raiz contém `plugins { id("com.android.application") }` sem versão e inclui blocos `android {}` e `dependencies {}` de módulo. Essa configuração está no arquivo errado.
- Existem arquivos chamados `build.gradle (1).kts` e `build.gradle (9).kts` com versões dos plugins, mas o Gradle não os reconhece como `build.gradle.kts`.
- `app/build.gradle.kts` deve conter a configuração Android e as dependências; o arquivo da raiz deve declarar as versões dos plugins com `apply false`.

## Conflito do ícone

- O manifesto do módulo usa `@mipmap/ic_launcher`, mas o repositório tem ícones extras na raiz e não tinha o conjunto correto de `mipmap-*` dentro de `app/src/main/res/`.
- O pacote de correção move o ícone adaptativo e os tamanhos de launcher para os caminhos de recursos do módulo Android.

## Workflow

- O workflow executado é `.github/workflows/build-apk.yml`.
- Um arquivo `build-apk.yml` solto na raiz não é um workflow do GitHub Actions.
- A configuração anterior não garantia que o código interativo estivesse no source set nem que a versão do módulo fosse a nova.

## Pacote de correção

`VIRTUS_0.4.2_PATCH.zip` contém os caminhos corrigidos, `versionName 0.4.2`, `versionCode 6`, o código interativo dentro de `app/src/main/java/...`, o calendário litúrgico, os recursos do ícone adaptativo e um workflow com verificações prévias.

## Limite de teste

O pacote foi verificado estruturalmente e o YAML foi validado. Não foi possível executar `:app:assembleDebug` neste ambiente por ausência do Android SDK/Gradle. A validação final de compilação deve ser feita pelo GitHub Actions.
