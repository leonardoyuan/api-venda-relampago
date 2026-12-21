# API Venda Relâmpago

[![CI](https://github.com/leonardoyuan/api-venda-relampago/actions/workflows/ci.yml/badge.svg)](https://github.com/leonardoyuan/api-venda-relampago/actions/workflows/ci.yml)

API de compra de produtos com estoque limitado que **nunca vende mais unidades do que existem**, mesmo com centenas de pessoas comprando o mesmo item no mesmo instante.

## O problema

Numa venda relâmpago, muita gente tenta comprar o último item ao mesmo tempo. O jeito mais óbvio de implementar a compra tem uma falha:

```java
Produto produto = repository.findById(id);    // as duas compras leem "estoque = 1"
if (produto.getEstoque() >= quantidade) {     // as duas passam na checagem
    produto.setEstoque(produto.getEstoque() - quantidade);
    repository.save(produto);                 // as duas salvam: 2 vendas de 1 item
}
```

Entre ler o estoque e salvar, outra requisição pode ler o mesmo valor. Resultado: o sistema vende o mesmo item duas vezes.

## A solução

A checagem e a baixa acontecem **num único comando, dentro do banco**:

```sql
UPDATE produto
   SET estoque = estoque - :quantidade
 WHERE id = :id
   AND estoque >= :quantidade
```

- O Postgres trava a linha do produto durante o `UPDATE`. Uma segunda compra simultânea espera a primeira terminar e **reavalia a condição com o estoque já atualizado**.
- Se nenhuma linha for alterada, não há estoque suficiente e a compra é recusada com `409 Conflict`.
- A baixa de estoque e a criação do pedido rodam **na mesma transação**: se salvar o pedido falhar, a baixa é desfeita.
- Como última defesa, a tabela tem `CHECK (estoque >= 0)`: mesmo com um bug na aplicação, o banco recusa estoque negativo.

**Por que essa abordagem e não as outras?**

| Abordagem | Por que não foi escolhida |
|---|---|
| Lock pessimista (`SELECT ... FOR UPDATE`) | Funciona, mas precisa de dois comandos e segura o lock por mais tempo. |
| Lock otimista (`@Version`) | Sob muita disputa, a maioria das compras falha por conflito e precisa de retry. |
| `UPDATE` condicional | Um comando só, lock pelo menor tempo possível, sem retry. ✅ |

## Stack

- **Java 21** e **Spring Boot 4** (Web MVC, Data JPA, Validation)
- **PostgreSQL 18** com migrations versionadas no **Flyway**
- **springdoc-openapi** para a documentação (Swagger UI)
- **JUnit 5**, **Mockito**, **MockMvc** e **Testcontainers** nos testes
- **Docker Compose** para rodar e **GitHub Actions** para a esteira de CI

## Como rodar

Só precisa do Docker:

```bash
docker compose up --build
```

Sobe o Postgres e a API. O Swagger fica em http://localhost:8080/swagger-ui.html.

Para rodar pela IDE, suba só o banco (`docker compose up -d postgres`) e inicie a aplicação com Java 21. A conexão é configurada pelas variáveis `DB_URL`, `DB_USER` e `DB_PASSWORD`, com padrões para desenvolvimento local.

## Endpoints

| Método | Rota | Descrição | Respostas |
|---|---|---|---|
| `POST` | `/produtos` | Cadastra um produto com estoque inicial | 201, 400 |
| `GET` | `/produtos/{id}` | Consulta um produto e o estoque atual | 200, 404 |
| `POST` | `/pedidos` | Compra um produto (máximo de 5 unidades por pedido) | 201, 400, 404, 409 |
| `GET` | `/pedidos/{id}` | Consulta um pedido | 200, 404 |

### Exemplo

```bash
# Cadastra um produto com 10 unidades
curl -X POST localhost:8080/produtos \
  -H "Content-Type: application/json" \
  -d '{"nome": "iPhone 17", "preco": 4999.90, "estoque": 10}'

# Compra 2 unidades
curl -X POST localhost:8080/pedidos \
  -H "Content-Type: application/json" \
  -d '{"produtoId": 1, "quantidade": 2}'
```

```json
{"id": 1, "produtoId": 1, "quantidade": 2, "valorTotal": 9999.80, "criadoEm": "2026-12-21T19:55:55Z"}
```

Os erros seguem o padrão **Problem Details (RFC 9457)**, e erros de validação listam todos os campos inválidos de uma vez.

### Vendo a concorrência na prática

Com a API rodando e um produto com 10 unidades, dispare 100 compras ao mesmo tempo (Linux, macOS ou Git Bash):

```bash
seq 1 100 | xargs -P 100 -I{} curl -s -o /dev/null -w '%{http_code}\n' \
  -X POST localhost:8080/pedidos -H "Content-Type: application/json" \
  -d '{"produtoId": 1, "quantidade": 1}' | sort | uniq -c
```

Resultado: exatamente **10 respostas `201`** e **90 respostas `409`**, com estoque final 0.

## Testes

```bash
./mvnw verify
```

São 20 testes em três níveis, rodados pela esteira de CI a cada push e pull request:

| Nível | Arquivo | O que garante |
|---|---|---|
| Integração | `CompraServiceIntegrationTest` | **50 compras simultâneas disputando 10 unidades resultam em exatamente 10 vendas**; pedidos maiores que o estoque restante são recusados; se salvar o pedido falhar, a baixa de estoque é desfeita |
| Unitário | `CompraServiceTest` | Regras da compra isoladas do banco, com Mockito |
| Controller | `PedidoControllerTest`, `ProdutoControllerTest` | Status HTTP, header `Location`, validação e formato dos erros |

Os testes de integração usam um Postgres real (Testcontainers), porque concorrência e transação dependem do comportamento do banco. Removendo a condição `estoque >= :quantidade`, o teste de concorrência falha, como deveria.

## Limitações conhecidas

- **Sem autenticação:** qualquer um pode cadastrar produtos e comprar.
- **Sem idempotência na compra:** se o cliente reenviar a mesma requisição (por exemplo, após um timeout), um segundo pedido é criado. Uma solução seria aceitar um header `Idempotency-Key`.
- **Sem cancelamento nem devolução de estoque.**
- **Um produto por pedido.**
- **Disputa numa única linha:** sob carga extrema, todas as compras do mesmo produto esperam em fila pela mesma linha do banco. Para volumes muito maiores, uma opção seria controlar o estoque em memória (Redis) ou processar os pedidos por fila.
