# Auditoria estática do VIRTUS 0.4

## Verificações feitas no pacote recebido

- O `applicationId` do projeto original e do pacote 0.4 é o mesmo: `br.com.virtus.app`.
- O `versionCode` original é 1 e o pacote 0.4 é 4; esta revisão eleva para 5, para que a atualização seja maior.
- A raiz tem um único `build.gradle.kts`, `settings.gradle.kts`, `app/` e `.github/workflows/build-apk.yml`.
- O Manifest aponta para `@mipmap/ic_launcher` e os ícones adaptativos existem.
- O código 0.4 contém ações de navegação (`NavigationBarItem`), cartões clicáveis, botão de adicionar, diálogo de cadastro/edição, exclusão e salvamento local por `SharedPreferences`.
- O calendário litúrgico está ligado a partir da tela inicial e da seção Fé.
- O workflow passou a verificar marcadores da versão 0.4.1 antes de compilar; isso deve impedir que o build produza silenciosamente uma versão antiga.

## Diagnóstico mais provável para o APK sem mudanças

O ZIP 0.4 tem os arquivos atualizados nos caminhos corretos, mas a compilação Android só usa os arquivos dentro de `app/`. Se o conteúdo tiver sido enviado para uma pasta adicional (por exemplo `VIRTUS_0.4_INTERATIVO/app/...`) ou se apenas arquivos Kotlin forem colocados soltos na raiz, o Gradle continuará compilando a cópia antiga existente em `app/src/main/...`.

Também é possível confundir uma execução antiga do workflow `blank.yml` com o workflow `build-apk.yml`. O `blank.yml` antigo deve ser apagado em `.github/workflows` pelo GitHub, para manter uma única rotina de compilação.

## Limite do teste nesta sessão

A auditoria confirma os caminhos, recursos, marcadores de interação e configurações por inspeção estática. Não foi possível executar uma compilação Android completa aqui porque o ambiente não dispõe de Android SDK/Gradle instalados. O workflow do GitHub é que fará a compilação real.
