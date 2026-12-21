# VIRTUS — Android

Projeto inicial do VIRTUS, um assistente pessoal Android com identidade vinho, dourado e marfim.

## Estado desta versão

Esta é uma base inicial de interface em Jetpack Compose. Ainda não contém todas as funcionalidades planejadas. Agenda persistente, tarefas, leituras, projetos, alarmes, widgets nativos, autenticação e sincronização em nuvem serão implementados e testados em etapas.

## Gerar o APK usando somente o celular

Este pacote inclui um fluxo de compilação na nuvem com GitHub Actions. Não é necessário instalar Android Studio no celular.

1. No navegador do celular, entre em https://github.com e crie uma conta ou faça login.
2. Crie um repositório novo chamado `virtus-android` (pode ser privado).
3. Extraia este ZIP no celular usando o gerenciador de arquivos. Envie o conteúdo da pasta `Projeto_VIRTUS` para a raiz do repositório, mantendo a pasta `.github`.
4. Abra a aba **Actions** do repositório. Se solicitado, habilite GitHub Actions.
5. Selecione **Build VIRTUS APK** e toque em **Run workflow**. Também haverá compilação automática a cada envio para a branch `main`.
6. Quando a execução terminar com sucesso, abra a execução e baixe o artefato `VIRTUS-debug-apk`.
7. Extraia o ZIP baixado e instale `app-debug.apk` no Android. Talvez seja necessário autorizar a instalação pelo navegador ou gerenciador de arquivos.

## Requisitos de compilação

- JDK 17
- Android SDK Platform 35 e Build Tools 35.0.0
- Gradle 8.11.1

O workflow configura esses componentes automaticamente.

## Identidade

- Nome: VIRTUS
- Ícone: cruz pátea dourada sobre fundo vinho
- Paleta: vinho `#521F32`, dourado `#C5A15B`, marfim `#F4EBDD`
- Application ID: `br.com.virtus.app`

## Observação sobre o APK

O workflow gera um APK de depuração (`debug`), adequado para instalar e testar. Para distribuição pública na Play Store, será necessário configurar assinatura de versão (`release`) e concluir testes adicionais.
