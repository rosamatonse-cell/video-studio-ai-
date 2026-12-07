# Social AI Studio

Aplicação Android em desenvolvimento para criação, edição e organização de conteúdo para TikTok, Instagram, Facebook e YouTube.

## Estado real desta versão
- Android nativo em Kotlin, compatível com Android 8.0 ou superior (API 26).
- Importar um vídeo do telefone, pré-visualizar e reproduzir/pausar.
- Definir o início e o fim de um trecho e exportar para MP4 com AndroidX Media3 Transformer.
- Painel inicial com canais sociais e meta editorial de três vídeos por dia.
- Verificação inicial Metricool: a marca Liedson Bbr tem TikTok e YouTube ligados.

## Ainda não implementado
- Geração de vídeo por IA a partir de texto ou imagem.
- Geração automática de voz, guiões e legendas.
- Calendário e fila automática de três publicações diárias.
- Sincronização em tempo real da ligação Metricool dentro da aplicação.
- Ligações de Instagram e Facebook.
- Publicação automática multi-rede.

A interface identifica estas funções como integrações futuras; não apresenta publicações, métricas ou ligações falsas.

## Compilar APK
O workflow GitHub Actions do repositório compila o APK debug após um push para main. Abre Actions, seleciona a execução mais recente e descarrega o artefacto APK quando o workflow terminar com sucesso.

## Tecnologia
- Kotlin e Android Views.
- AndroidX Media3 Transformer.
- Android Storage Access Framework.
- GitHub Actions para compilar o APK.
