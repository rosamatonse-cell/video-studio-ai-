# Video Studio AI

Aplicação Android independente do GESTOR AI, feita para Android 8.0 ou superior (API 26), incluindo Android 11.

## Funcionalidades desta versão
- Importar um vídeo do armazenamento do telefone.
- Pré-visualizar e reproduzir/pausar o vídeo.
- Definir o segundo inicial e final.
- Cortar e exportar o trecho selecionado para MP4 com AndroidX Media3 Transformer.
- Guardar o MP4 na pasta privada da aplicação: Android/data/com.liedson.videostudio/files/Movies.

## Compilar APK
O GitHub Actions compila automaticamente a versão debug sempre que há um push na branch `main`.
1. Abre o separador **Actions**.
2. Entra na execução mais recente de **Build Android APK**.
3. Aguarda o estado **Success**.
4. Descarrega o artefacto `video-studio-ai-debug-apk` e extrai `app-debug.apk`.

## Limitações atuais
Esta versão é um editor local básico, não um gerador de vídeo por texto/imagem com IA. Não inclui ainda legendas automáticas, transições, edição de várias faixas, voz IA ou geração de vídeo IA.

OpenCut Mobile é a referência para a experiência Android de edição. HyperFrames e OpenMontage são sistemas de renderização/produção orientados a execução web/servidor; ainda não estão ligados a um backend nesta versão. Não são executados localmente no telefone.

## Tecnologia
- Kotlin e Android Views.
- AndroidX Media3 Transformer para exportar MP4.
- Android Storage Access Framework para selecionar vídeos.
- GitHub Actions para compilar o APK.

O projeto é separado e não contém integrações nem credenciais do GESTOR AI.
