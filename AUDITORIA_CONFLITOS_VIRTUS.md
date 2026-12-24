# Auditoria de conflitos e integração — VIRTUS

**Revisão:** 24 de dezembro de 2026  
**Repositório:** `miguelmt00/virtus-android`

Este documento substitui o diagnóstico histórico abaixo como referência do estado atual. As observações antigas sobre versão 0.1.0/0.4.2 e sobre arquivos fora do source set descrevem problemas de etapas anteriores do projeto, não o estado atual da branch de desenvolvimento.

## Estado verificado

- Branch de desenvolvimento: `feat/rosary-20-mysteries-v2`.
- HEAD verificado na revisão: `a1272b3878bf0e0a05988a012a0da8e9993b1a52`.
- Base: `main` em `d00475a343822bfadc08c53f0489f9875818c82d`.
- Comparação: 71 commits à frente e 0 atrás.
- PR #3: aberto, Draft, destino `main`; GitHub reporta `mergeable=true`.
- GitHub Actions #242: sucesso no HEAD acima, incluindo testes unitários, assembleDebug, verificação e upload do APK.
- Nenhuma alteração foi feita em `main`.

## Pull requests

### PR #3 — Santo Terço contemplativo e Calendário Litúrgico
- Estado: aberto, Draft.
- Branch: `feat/rosary-20-mysteries-v2` → `main`.
- Sem conflito de merge reportado pelo GitHub na revisão.
- Continua sendo a linha principal de desenvolvimento desta etapa.

### PR #1 — identidade visual e lembretes diários
- Estado: aberto, Draft.
- Branch: `feat/virtus-home-notifications` → `main`.
- GitHub reporta `mergeable=false` e `mergeable_state=dirty`: existe conflito de integração.
- Contém alterações em lembretes, tela inicial, tema e ícone de notificação. Não mesclar diretamente; revisar o que ainda é útil e reaplicar de forma controlada na branch atual, se necessário.

### PR #2 — fundação de design UI/UX
- Estado: aberto, não Draft.
- Branch: `design/ui-ux-pro-max-foundation` → `feat/virtus-reminders-streak-rosary-07`.
- GitHub reporta mergeabilidade e estado `clean`, mas a base é uma branch intermediária, não `main`.
- A descrição menciona VIRTUS 0.7.0 e paleta vinho/dourado/marfim, enquanto a branch principal atual do PR #3 está em 0.4.4. Reconciliar a cadeia de branches e versões antes de qualquer integração.

## Ícone e identidade visual

- O Manifest usa `@mipmap/ic_launcher` e `@mipmap/ic_launcher_round`.
- Os recursos adaptativos apontam para `@color/virtus_icon_background` e `@drawable/virtus_launcher_foreground`.
- O fundo atual é vinho `#521F32`; o foreground é uma cruz vetorial dourada de quatro braços com contorno circular.
- O PNG `virtus_icon.png` é uma arte dourada sobre fundo vinho, mas não é a origem do foreground adaptativo atualmente referenciado pelo launcher.
- A Cruz de Malta azul-marinho e dourada discutida recentemente ainda é uma direção de design, não uma implementação aprovada. Não substituir o ícone ou a paleta geral antes de comparar propostas e decidir o escopo.

## Pendências técnicas/documentais identificadas

1. O README anterior descrevia a versão 0.4.1 e instruía upload/commit diretamente em `main`; foi atualizado para 0.4.4 e para o fluxo pela branch de desenvolvimento.
2. O repositório não contém Gradle Wrapper (`gradlew` e `gradle/wrapper`). O workflow atual continua compilando porque instala Gradle 8.11.1 explicitamente; adicionar wrapper para builds locais reproduzíveis.
3. O workflow ainda usa `sdkmanager` legado e emite aviso de descontinuação; migrar para Android CLI recomendada.
4. Continuar curadoria das 14 imagens restantes do Santo Terço e validar em aparelho físico.
5. Revisar dados e biografias do Calendário Litúrgico com fontes confiáveis.

## Conclusão

Não foi identificado conflito de integração no PR #3 na revisão atual. O conflito real reportado é no PR #1. O PR #2 está limpo, mas depende de uma branch intermediária e precisa de decisão de organização. Manter `main` intacta e não mesclar nenhum PR sem revisão e autorização explícita.
