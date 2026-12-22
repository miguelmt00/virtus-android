# VIRTUS 0.4.1 — projeto Android completo

Este ZIP já está organizado como raiz do repositório. Depois de extrair, você deve ver `app/`, `.github/`, `build.gradle.kts` e `settings.gradle.kts` no mesmo nível.

## Atualização no GitHub

1. Extraia o ZIP.
2. Abra `miguelmt00/virtus-android` → **Add file** → **Upload files**.
3. Arraste o **conteúdo** da pasta extraída, sem colocar tudo dentro de uma pasta extra.
4. Confirme que os caminhos enviados começam por `app/` e `.github/` e substituem os arquivos de mesmo caminho.
5. Faça o commit na branch `main`.
6. Em **Actions**, escolha a execução **Build VIRTUS APK** e baixe o artefato `VIRTUS-0.4.1-debug-apk`.

## Como evitar instalar um APK antigo

O workflow agora verifica `versionCode = 5`, `versionName = 0.4.1`, o formulário de cadastro e as telas interativas antes de compilar. Se os arquivos dentro de `app/src/main/...` não tiverem sido substituídos, a etapa de verificação falhará em vez de criar um APK desatualizado.

O `applicationId` permanece `br.com.virtus.app`, para permitir atualizar a instalação anterior.

## Funcionalidades incluídas

- Navegação entre Início, Agenda, Tarefas, Leituras, Projetos e Fé.
- Cartões rápidos clicáveis.
- Agenda: cadastrar, editar e excluir compromissos com data e horário em campos de texto.
- Tarefas: cadastrar, editar, excluir e concluir.
- Leituras: cadastrar materiais e acompanhar o progresso com controle deslizante.
- Projetos: cadastrar, editar, excluir e marcar como concluídos.
- Fé: intenções de oração e anotações de Lectio Divina salvas localmente.
- Calendário litúrgico: navegação por mês, busca, filtros e breves descrições.
- Ícone adaptativo do Android.

## Limitações ainda existentes

A data e o horário da Agenda são digitados manualmente (ainda não há seletor visual de calendário/relógio). O módulo Agenda ainda não programa notificações; o módulo Fé guarda um conjunto atual de anotações de Lectio Divina, sem histórico diário separado. Não há sincronização em nuvem.
