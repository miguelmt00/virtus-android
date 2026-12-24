# VIRTUS — Curadoria de imagens do Santo Terço

## Objetivo

Construir uma coleção de imagens sacras que represente corretamente cada um dos 20 mistérios do Rosário e sustente uma experiência de oração visualmente contínua.

A referência estética aprovada é a pintura sacra clássica dos séculos XVI–XVIII: composição clara, figuras reconhecíveis, luz natural ou dourada, profundidade pictórica e tratamento reverente. A imagem deve ajudar a pessoa a identificar e contemplar o episódio bíblico.

## Regras visuais

- Uma única obra por mistério. Não usar colagens, dípticos, mosaicos, montagens ou resultados com duas cenas independentes.
- A cena precisa corresponder ao mistério específico; semelhança de palavras no título não basta.
- Priorizar pinturas completas, com boa resolução e composição legível em tela de celular.
- Preservar a composição original. Evitar cortes que removam personagens centrais; preferir ajustar o enquadramento com margens neutras quando necessário.
- Manter uma moldura e proporção consistentes entre as imagens, sem colocar créditos, licenças, links ou nomes de acervos sobre a tela de oração.
- Preferir arquivos locais empacotados no app para funcionamento sem internet e para evitar resultados diferentes a cada busca.
- Manter procedência, licença e URL de origem somente na documentação interna do repositório.

## Critério de direitos de uso

Priorizar arquivos identificados individualmente como CC0, domínio público ou Open Access com permissão explícita para copiar, modificar e distribuir. A condição da pintura original não basta: é necessário conferir também os direitos da fotografia ou digitalização escolhida.

Não selecionar automaticamente arquivos sob CC BY, BY-SA ou outras licenças que imponham obrigações de atribuição/compartilhamento incompatíveis com a experiência definida. A ausência de créditos na interface não elimina obrigações legais de uma licença.

## Primeira curadoria — candidatos verificados

| Mistério / cena | Obra e acervo | Direitos e adequação | Estado |
|---|---|---|---|
| Gozosos 1 — Anunciação | Philippe de Champaigne, *The Annunciation*, The Met, 2004.31. Pintura, 3.741 × 3.658 px. | CC0 identificado na página individual do arquivo. Pintura barroca do século XVII; candidata forte para o padrão visual. | Primeira remessa — recurso local |
| Gozosos 2 — Visitação | Domingos António de Sequeira, *Visitation*, The Met, 80.3.514. Desenho, 2.387 × 3.916 px. | CC0 identificado na página individual. A cena corresponde, mas é desenho, não pintura a óleo; usar apenas se a curadoria aceitar variedade de técnica. | Reserva |
| Gozosos 3 — Nascimento de Jesus | Juan Bautista Maíno, *Adoration of the Shepherds*, 1615–1620, Meadows Museum. Óleo sobre tela, 3.421 × 4.416 px. | CC0 1.0 identificado na página individual. Correspondência forte com a Natividade. | Primeira remessa — recurso local |
| Luminosos 1 — Batismo no Jordão | Sébastien Bourdon, *The Baptism of Christ*, The Met, 1974.2. Pintura, 2.880 × 3.722 px. | CC0 identificado na página individual. Pintura do século XVII e enquadramento vertical; correspondência exata. | Primeira remessa — recurso local |
| Luminosos 5 — Instituição da Eucaristia | Sebastiano Ricci, *The Last Supper*, 1713/1714, National Gallery of Art, 1943.4.32. Óleo sobre tela. | A NGA identifica a imagem como livre e em domínio público. Pintura única, sem divisão em painéis. | Primeira remessa — recurso local |
| Gloriosos 1 — Ressurreição | Johann König, *The Resurrection of Christ*, 1622, Cleveland Museum of Art, 2017.192. Óleo sobre cobre. | API oficial confirma share_license_status CC0 e disponibiliza versão print de 2.561 × 3.400 px. | Primeira remessa — recurso local |
| Gloriosos 4 — Assunção | Noël Coypel, *The Assumption of the Virgin*, The Met, 1981.15.3. Desenho, 2.987 × 3.761 px. | CC0 identificado na página individual. Representa o episódio, mas é desenho; manter como reserva até encontrar uma pintura com correspondência estética melhor. | Reserva |
| Gloriosos 5 — Coroação de Maria | Annibale Carracci, *The Coronation of the Virgin*, The Met, 1971.155. Óleo sobre tela, 3.803 × 3.153 px. | CC0 identificado na página individual. Composição clássica, luminosa e muito próxima da estética aprovada. | Primeira remessa — recurso local |

### Fontes dos candidatos

- Champaigne — Anunciação (The Met / CC0): https://commons.wikimedia.org/wiki/File:The_Annunciation_MET_DT5656.jpg
- Sequeira — Visitação (The Met / CC0): https://commons.wikimedia.org/wiki/File:Visitation_MET_DP800656.jpg
- Maíno — Adoração dos Pastores (CC0): https://commons.wikimedia.org/wiki/File:Adoration_of_the_Shepherds,_by_Juan_Bautista_Maino,_Spanish,_1615-1620,_oil_on_canvas_-_Meadows_Museum_-_Southern_Methodist_University_-_DSC05409.jpg
- Bourdon — Batismo de Cristo (The Met / CC0): https://commons.wikimedia.org/wiki/File:The_Baptism_of_Christ_MET_DT10696.jpg
- Sebastiano Ricci — Última Ceia (NGA / domínio público): https://www.nga.gov/artworks/12130-last-supper
- König — Ressurreição (Cleveland Museum of Art / Open Access): https://www.clevelandart.org/art/2017.192
- Coypel — Assunção (The Met / CC0): https://commons.wikimedia.org/wiki/File:The_Assumption_of_the_Virgin_MET_DP200980.jpg
- Carracci — Coroação da Virgem (The Met / CC0): https://commons.wikimedia.org/wiki/File:The_Coronation_of_the_Virgin_MET_DT11343.jpg

## Primeira remessa — arquivos Android

O script `scripts/fetch_rosary_artwork.py` baixa e otimiza as obras aprovadas para `app/src/main/res/drawable-nodpi/`, mantendo a composição integral (sem recortes) e limitando a maior dimensão a 1.600 px.

| Recurso Android | Mistério | Obra | Origem | Direitos |
|---|---|---|---|---|
| `mystery_joyful_1.jpg` | Gozosos 1 | Anunciação — Philippe de Champaigne | The Met Open Access API | Domínio público / CC0 |
| `mystery_joyful_3.jpg` | Gozosos 3 | Adoração dos Pastores — Juan Bautista Maíno | Meadows Museum / Wikimedia Commons | CC0 |
| `mystery_luminous_1.jpg` | Luminosos 1 | Batismo de Cristo — Sébastien Bourdon | The Met Open Access API | Domínio público / CC0 |
| `mystery_luminous_5.jpg` | Luminosos 5 | Última Ceia — Sebastiano Ricci | National Gallery of Art | Domínio público |

| `mystery_glorious_1.jpg` | Gloriosos 1 | Ressurreição — Johann König | Cleveland Museum of Art | share_license_status: CC0 |
| `mystery_glorious_5.jpg` | Gloriosos 5 | Coroação da Virgem — Annibale Carracci | The Met Open Access API | Domínio público / CC0 |

O workflow `.github/workflows/build-apk.yml` executa o script em uma branch de desenvolvimento, persiste os JPEGs baixados no GitHub e verifica a presença de cada arquivo antes dos testes e da compilação. Para a obra do Cleveland Museum, a origem escolhida é a URL `2017.192_print.jpg`; não usar o TIFF integral de aproximadamente 500 MB. A Última Ceia usa o arquivo IIIF original da National Gallery of Art (obra 1943.4.32), indicada pelo museu como domínio público.

### URLs dos arquivos locais

- Anunciação — API do Met, objeto 438724, `isPublicDomain=true`: https://collectionapi.metmuseum.org/public/collection/v1/objects/438724. Imagem original: https://images.metmuseum.org/CRDImages/ep/original/DT5656.jpg
- Batismo — API do Met, objeto 435755, `isPublicDomain=true`: https://collectionapi.metmuseum.org/public/collection/v1/objects/435755. Imagem original: https://images.metmuseum.org/CRDImages/ep/original/DT10696.jpg
- Coroação — API do Met, objeto 435853, `isPublicDomain=true`: https://collectionapi.metmuseum.org/public/collection/v1/objects/435853. Imagem original: https://images.metmuseum.org/CRDImages/ep/original/DP-27033-001.jpg
- Natividade — arquivo individual CC0: https://commons.wikimedia.org/wiki/File:Adoration_of_the_Shepherds,_by_Juan_Bautista_Maino,_Spanish,_1615-1620,_oil_on_canvas_-_Meadows_Museum_-_Southern_Methodist_University_-_DSC05409.jpg
- Última Ceia — National Gallery of Art, obra 1943.4.32, imagem de domínio público: https://www.nga.gov/artworks/12130-last-supper. Arquivo IIIF: https://api.nga.gov/iiif/0db8b561-cb20-4940-bc13-3cf247f9c078/full/full/0/default.jpg?attachment_filename=the_last_supper_1943.4.32.jpg
- Ressurreição — Cleveland Museum of Art, obra 2017.192, API confirma `share_license_status=CC0`: https://openaccess-api.clevelandart.org/api/artworks/2017.192. Arquivo print: https://openaccess-cdn.clevelandart.org/2017.192/2017.192_print.jpg

## Fontes prioritárias para continuar a busca

- The Met Open Access: imagens de obras em domínio público disponibilizadas sob CC0, com arquivos de alta resolução e API oficial. https://www.metmuseum.org/pt/hubs/open-access
- National Gallery of Art — Free Images and Open Access: imagens de obras em domínio público para uso comercial e não comercial, sem taxa de acesso. https://www.nga.gov/artworks/free-images-and-open-access
- Cleveland Museum of Art — Open Access: verificar a situação de cada objeto em sua página individual. https://www.clevelandart.org/open-access

## Referências analisadas e não selecionadas

- *The Baptism of Christ* (Verrocchio e Leonardo), arquivo Wikimedia Commons: CC BY-SA 4.0. A licença exige atribuição, link para a licença e compartilhamento pela mesma licença; não foi selecionado para esta coleção.
- A fotografia de *La Résurrection du Christ* de Annibale Carracci no Louvre apresenta crédito de fotógrafo/museu e condições próprias da imagem digital. A idade da pintura, sozinha, não autoriza reutilizar essa fotografia.
- Resultados de lojas de reproduções, blogs e páginas sem licença clara podem servir como referência estética, mas não devem ser empacotados no aplicativo.

## Pendências de curadoria

- Encontrar e verificar candidatos específicos para os demais mistérios, sem preencher lacunas com imagens genéricas.
- Conferir visualmente cada arquivo em tela de celular antes de incorporá-lo.
- Preferir um conjunto que mantenha unidade estética, mas sem distorcer o episódio bíblico apenas para forçar uniformidade.
- Registrar licença e proveniência dos 20 arquivos neste documento.
- Confirmar que a primeira execução do workflow conseguiu baixar, otimizar e persistir os seis JPEGs no GitHub.
- Encontrar e verificar candidatas para os 14 mistérios restantes, sem preencher lacunas com imagens genéricas.
- Testar o comportamento offline no aparelho após a incorporação da primeira remessa.

**Status:** seis obras selecionadas e mapeadas para recursos Android locais; a primeira execução de incorporação automática pelo GitHub Actions ainda precisa ser confirmada. As outras 14 imagens seguem em curadoria.
