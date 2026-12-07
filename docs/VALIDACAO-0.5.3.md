# Validação 0.5.3 (158)

Base exclusiva: UaiTeclado-v0.5.2-source.zip (157). Mudanças restritas a CorrectionContext e AgreementCorrection, testes e metadados/documentação. Proteção heurística de clíticos após determinante + possível substantivo e pronomes indefinidos/interrogativos. Concordância com realmente, apenas, só e ambos/ambas. Não há análise sintática completa; a regra pode preservar grafias sem acento que o usuário desejaria corrigir.

Validação: 66 testes Python, 50 métodos Kotlin/JVM de autocorreção, 521 asserções (incluindo 2 novos métodos), assets lexicais reais e substitutos mínimos de JUnit. Compilação Android/Gradle e homologação no aparelho não executadas. Sem novos logs de CI. Não foram medidos ganhos globais de precisão ou desempenho.

Homologar: «a empresa a fabrica», «ninguém a fabrica», «o professor a critica» preservados; «visitei a fabrica» vira «visitei a fábrica»; «Nós só vai» vira «Nós só vamos»; «Ambos vai» vira «Ambos vão»; preservar «entre ambos vai» e sujeitos coordenados. Testar opções de acento, autocorreção segura, desfazer, seleção e contexto truncado. Repetir homologação dos Ajustes gerais, câmera do painel de emoticons e cortes da 0.5.2. Próxima etapa 0.5.4: memória.
