# VIRTUS — sistema visual

Este documento registra a fundação visual aplicada ao aplicativo Android.

## Direção de arte

- **Caráter:** espiritual, contemplativo, clássico e contemporâneo.
- **Paleta:** vinho profundo, dourado envelhecido, marfim e tons de tinta.
- **Tipografia:** serifada nos títulos de maior destaque; sans-serif legível para leitura e controles.
- **Superfícies:** cartões claros e discretos, com cantos consistentes e hierarquia por espaçamento — sem excesso de sombras, brilhos ou gradientes.
- **Ícones:** vetoriais e semanticamente reconhecíveis; não usar emojis como substitutos de ícones de interface.

## Tokens

As cores primitivas e semânticas ficam em `VirtusPalette`, em
`ui/theme/Theme.kt`. Espaçamentos compartilhados ficam em `VirtusSpacing`.
Componentes devem preferir `MaterialTheme.colorScheme`, `typography` e
`shapes` em vez de criar novas cores ou medidas isoladas.

## Regras de experiência

1. Manter contraste legível entre texto, fundo e estados selecionados.
2. Não comunicar estado apenas por cor: combinar cor com texto, ícone ou progresso.
3. Preservar alvos de toque confortáveis e rótulos claros.
4. Permitir que textos longos quebrem linha sem cortar informações essenciais.
5. Usar hierarquia tipográfica consistente e evitar texto auxiliar excessivamente pequeno.
6. Respeitar a identidade do VIRTUS; não importar paletas genéricas de dashboards ou gradientes “AI”.
7. Toda ação deve ter estado visual claro; ações destrutivas precisam de confirmação.
8. Manter o conteúdo e os dados existentes ao refinar a apresentação.

## Escopo desta etapa

Esta etapa centraliza a identidade e configura o tema Material 3. Não altera
persistência, notificações, regras litúrgicas, navegação funcional nem o widget
Android. As próximas telas devem migrar gradualmente para os tokens sem
recriar cores locais.
