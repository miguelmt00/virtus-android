# Como aplicar a atualização VIRTUS 0.2

Esta é uma atualização de código-fonte, não é o APK pronto.

## Arquivo principal obrigatório

Substitua no GitHub:

`app/src/main/java/br/com/projetopessoal/assistente/ui/AssistantApp.kt`

Use o arquivo `AssistantApp.kt` incluído neste pacote. Abra o arquivo novo no Bloco de Notas, copie todo o conteúdo, abra o arquivo correspondente no GitHub, clique no lápis, substitua tudo e faça Commit changes.

## Versão do aplicativo

Substitua também `app/build.gradle.kts` pelo arquivo incluído para atualizar `versionCode` para 2 e `versionName` para 0.2.0.

## Workflow

O pacote contém uma versão atualizada de `.github/workflows/build-apk.yml`. O workflow atual do repositório já gerou o APK com sucesso; portanto, não precisa substituí-lo agora se ele continua funcionando.

## Depois

Faça commit das alterações. A aba Actions iniciará uma nova compilação. Baixe o artefato `VIRTUS-debug-apk` quando o run terminar com sucesso.
