# Validação 0.2.6 (135)

Base: UaiTeclado-v0.2.5-source.zip (134).

- 51 testes Python, 12 verificações Kotlin isoladas (ordem, migração, visibilidade e concordância) e 33 XML validados. Catálogo com 354 linhas de categorias/chaves únicas, 15 entradas novas. Testes JUnit ampliados; suíte Gradle e correção ponta a ponta não executadas.
- Nova ordem padrão Menu, Área, Traduzir, Colar, Voz, Corrigir. Melhorar acessível no menu; o usuário pode fixá-lo novamente. Migração única de sequência salva idêntica ao padrão antigo; outras sequências preservadas. Homologar migração, restauração e campos privados (Colar oculto).
- Concordância: não inferir sujeito simples após “nem”; testar junto aos demais conectores. Novas grafias explícitas respeitam opções existentes; não há medição independente de acurácia.
- SDK 36, assinatura, identidade, dependências e workflow preservados (arquivos .github comparados byte a byte). Build Android e homologação pendentes, sem logs novos.
