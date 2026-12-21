# VIRTUS 0.4 — atualização interativa

Este pacote contém um projeto Android completo, com estrutura diretamente compatível com o repositório `miguelmt00/virtus-android`.

## O que muda

- Ícone de aplicativo redesenhado e configurado como ícone adaptativo do Android.
- Abas inferiores funcionais: Início, Agenda, Tarefas, Leituras, Projetos e Fé.
- Cartões de acesso rápido na tela inicial clicáveis.
- Agenda: cadastrar, editar e excluir compromissos com data e horário.
- Tarefas: cadastrar, editar, excluir e marcar como concluídas.
- Leituras: cadastrar livros e atualizar o progresso.
- Projetos: cadastrar, editar, excluir e marcar como concluídos.
- Fé: registrar intenções e salvar anotações de Lectio Divina localmente.
- Calendário litúrgico integrado com busca, filtros e descrições.
- Dados do organizador e da Lectio Divina guardados no próprio aparelho via SharedPreferences.
- `applicationId` preservado (`br.com.virtus.app`) para atualizar a instalação existente em vez de instalar como outro aplicativo.

## Como atualizar o repositório

1. Extraia este ZIP. Os arquivos e pastas estão no nível raiz do projeto: `app/`, `.github/`, `build.gradle.kts`, `settings.gradle.kts` etc.
2. No computador, abra a pasta extraída e confirme que `.github` está presente.
3. No GitHub, abra `miguelmt00/virtus-android` → **Add file** → **Upload files**.
4. Arraste o conteúdo extraído (não o ZIP fechado) para a página de upload, mantendo a estrutura de pastas. Aceite substituir os arquivos com o mesmo caminho.
5. Faça o commit na branch `main`.
6. Abra **Actions** e acompanhe **Build VIRTUS APK**. O artefato esperado é `VIRTUS-0.4-debug-apk`.

## Importante

Esta é uma atualização do código-fonte. O APK precisa ser compilado pelo GitHub Actions. A compilação real e o teste em aparelho devem ser confirmados depois do envio. A versão usa armazenamento local; não inclui sincronização em nuvem nem notificações programadas.
