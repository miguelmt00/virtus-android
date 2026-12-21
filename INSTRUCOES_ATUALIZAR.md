# Atualização VIRTUS 0.3 — Calendário Litúrgico

## Arquivos incluídos

Este pacote contém apenas arquivos que devem ser adicionados ou substituídos no repositório existente:

- `build.gradle.kts` — configuração dos plugins na raiz.
- `settings.gradle.kts` — repositórios de plugins e dependências.
- `app/build.gradle.kts` — configuração do módulo Android, versão 0.3.0.
- `app/src/main/java/br/com/projetopessoal/assistente/ui/AssistantApp.kt` — integração do Calendário Litúrgico na tela inicial e na seção Fé.
- `app/src/main/java/br/com/projetopessoal/assistente/ui/LiturgicalCalendar.kt` — novo calendário, dados e interface.

## Como aplicar

1. Faça download e extraia `VIRTUS_0.3_Calendario_Liturgico.zip`.
2. Abra o repositório `virtus-android` no GitHub.
3. Adicione os arquivos extraídos mantendo exatamente as mesmas pastas e caminhos.
4. Substitua os arquivos existentes com o mesmo caminho.
5. Faça commit na branch `main`.
6. O workflow existente em `.github/workflows/build-apk.yml` deve iniciar uma nova execução automaticamente.
7. Quando a execução terminar com `Success`, baixe o artifact `VIRTUS-debug-apk` e instale o APK atualizado.

## Não substituir

Mantenha os seguintes arquivos que já estão no seu repositório:

- `.github/workflows/build-apk.yml`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/br/com/projetopessoal/assistente/MainActivity.kt`
- `app/src/main/java/br/com/projetopessoal/assistente/ui/theme/Theme.kt`
- `app/src/main/res/drawable-nodpi/virtus_icon.png`
- `gradle.properties` e `.gitignore`

## Observações importantes

- A versão 0.3 adiciona o Calendário Litúrgico como um módulo dentro do VIRTUS existente.
- O calendário usa o Brasil como base e calcula as principais celebrações móveis a cada ano.
- Existem 289 registros fixos, distribuídos em 267 datas, além de celebrações móveis calculadas por ano. Algumas datas podem ter mais de um santo ou celebração; outras datas ainda não possuem uma ficha individual nesta primeira base.
- "Solenidade", "Festa", "Memória" e "Memória facultativa" são graus litúrgicos. "Próprio do Brasil" indica inscrição no calendário próprio nacional, não um grau litúrgico. "Recordação hagiográfica" é informação devocional e não significa que a celebração seja obrigatória na Missa.
- A memória da Bem-aventurada Lindalva em 7 de janeiro está identificada como própria/local da Arquidiocese de São Salvador da Bahia, não como celebração universal do Brasil.
- Os dados são embutidos no APK e funcionam offline. Não existe ainda sincronização automática de calendário.
