# Validação 0.2.5 (134)

Base: UaiTeclado-v0.2.4-source.zip (133).

- 51 testes Python aprovados; 13 verificações Kotlin isoladas de validação e correspondência de atalhos; XML validados. Dois testes JUnit de integração acrescentados, não executados sem Gradle.
- Atalhos locais, opcionais, desligados por padrão. Até 100 entradas, abreviações ASCII de 2–20 caracteres iniciadas por letra, texto até 500 unidades UTF-16. Espaço manual expande token completo, ignorando caixa; não há desfazer exclusivo. Edição/exclusão em Digitação e sugestões.
- Homologar expansão, seleção, meio de palavra, cursor desconhecido, campos privados, pesquisa/endereço, falhas de edição, mudança de campo e preservação de autocorreção. Não cadastrar dados sensíveis.
- SDK 36, identidade, assinatura e workflow preservados. Sem Gradle/SDK Android disponível e sem logs novos: build e teste no aparelho pendentes.
