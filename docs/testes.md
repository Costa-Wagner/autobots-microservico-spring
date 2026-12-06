# 🧪 Roteiro de testes — ATV.V (APIs de consulta do AutoBots)

Testes contra os 6 serviços no ar: automanager (8080) e as APIs `clientes` (8081), `funcionarios` (8082), `catalogo` (8083), `vendas` (8084) e `veiculos` (8085). A numeração continua em T179. Os testes da ATV.IV (T109 a T178) estão em [testes-atviv.md](testes-atviv.md).

## Como executar
- Reiniciar o automanager antes (volta ao estado do Runner) e subir as 5 APIs.
- Rodar `apis/testar-apis.sh` com o Git Bash. O script faz login com `admin`, `dompedrofuncionario` (vendedor) e `dompedrocliente`, executa os testes T179 a T226 e imprime só as divergências, mais o total de aprovados.
- O token vale 10 minutos: o script gera tokens novos a cada execução.

## Dados usados (Runner)
- Empresa 1, usuários 1 (vendedor), 2 (fornecedor), 3 (cliente), 4 (admin) e 5 (gerente).
- 2 vendas (ambas do veículo 1), 1 mercadoria com estoque e 2 serviços com data de cadastro.

## Testes automatizados (T179–T226)

### clientes (8081)

- T179: admin lista os clientes. Esperado: `200`.
- T180: vendedor lista os clientes. Esperado: `200`.
- T181: cliente não lista (403 do automanager repassado). Esperado: `403`.
- T182: empresa inexistente. Esperado: `404`.
- T183: sem token. Esperado: `401`.
- T184: token adulterado. Esperado: `401`.
- T185: resposta sem credenciais. Esperado: `0`.
- T186: resposta sem links internos. Esperado: `0`.
- T187: só perfil CLIENTE (sem fornecedor). Esperado: `0`.
- T188: cliente do Runner presente. Esperado: `1`.

### funcionarios (8082)

- T189: admin lista os funcionários. Esperado: `200`.
- T190: sem token. Esperado: `401`.
- T191: cliente sem acesso. Esperado: `403`.
- T192: empresa inexistente. Esperado: `404`.
- T193: resposta sem credenciais. Esperado: `0`.
- T194: resposta sem links internos. Esperado: `0`.
- T195: vendedor presente. Esperado: `1`.
- T196: gerente presente. Esperado: `1`.
- T197: cliente fora da lista. Esperado: `0`.

### catalogo (8083)

- T198: admin consulta o catálogo. Esperado: `200`.
- T199: vendedor consulta o catálogo. Esperado: `200`.
- T200: cliente sem acesso. Esperado: `403`.
- T201: sem token. Esperado: `401`.
- T202: empresa inexistente. Esperado: `404`.
- T203: resposta sem links internos. Esperado: `0`.
- T204: lista de mercadorias presente. Esperado: `1`.
- T205: os 2 serviços do Runner com data de cadastro. Esperado: `2`.

### vendas (8084)

- T206: admin lista as vendas. Esperado: `200`.
- T207: vendedor lista as suas vendas. Esperado: `200`.
- T208: cliente lista as suas vendas. Esperado: `200`.
- T209: sem token. Esperado: `401`.
- T210: empresa inexistente. Esperado: `404`.
- T211: data fora do formato. Esperado: `400`.
- T212: inicio depois de fim. Esperado: `400`.
- T213: 2 vendas do Runner. Esperado: `2`.
- T214: resposta sem links internos. Esperado: `0`.
- T215: resposta sem credenciais. Esperado: `0`.
- T216: período de hoje inclui as 2 vendas. Esperado: `2`.
- T217: período futuro vazio. Esperado: `0`.
- T218: período passado vazio. Esperado: `0`.

### veiculos (8085, chama a API vendas)

- T219: admin lista os veículos atendidos. Esperado: `200`.
- T220: sem token. Esperado: `401`.
- T221: 404 da API vendas repassado. Esperado: `404`.
- T222: data fora do formato. Esperado: `400`.
- T223: 1 veículo distinto. Esperado: `1`.
- T224: veículo com 2 atendimentos. Esperado: `1`.
- T225: resposta sem links internos. Esperado: `0`.
- T226: período futuro devolve lista vazia. Esperado: `[]`.

## Testes manuais (T227)

- T227: com a API `vendas` parada, `GET /empresa/1/veiculos` devolve 503 `{"erro":"Serviço de vendas indisponível"}`. Aprovado.

## Resumo
- T179–T226: automatizados por `apis/testar-apis.sh`. Resultado: 48/48 aprovados.
- T227: manual. Aprovado.
