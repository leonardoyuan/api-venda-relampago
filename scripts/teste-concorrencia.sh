#!/bin/sh
# Demonstra que a API não vende acima do estoque sob compras simultâneas.
# Uso: docker compose run --rm teste-concorrencia
set -eu

API="${API_URL:-http://app:8080}"
ESTOQUE="${ESTOQUE:-10}"
COMPRADORES="${COMPRADORES:-100}"

echo "Aguardando a API ficar pronta..."
until curl -sf "$API/v3/api-docs" > /dev/null; do sleep 1; done

# Cadastra o produto e guarda o número (id) que a API devolveu
PRODUTO_ID=$(curl -sf -X POST "$API/produtos" -H 'Content-Type: application/json' \
	-d "{\"nome\": \"Produto de teste\", \"preco\": 100.00, \"estoque\": $ESTOQUE}" \
	| sed -n 's/.*"id":\([0-9]*\).*/\1/p')

echo "Produto $PRODUTO_ID criado com $ESTOQUE unidades."
echo "Disparando $COMPRADORES compras simultâneas..."

# Faz todas as compras ao mesmo tempo, como se fossem várias pessoas clicando juntas.
# De cada compra, guarda só a resposta: 201 = comprou, 409 = acabou o estoque.
RESULTADOS=$(seq 1 "$COMPRADORES" | xargs -P "$COMPRADORES" -I{} \
	curl -s -o /dev/null -w '%{http_code}\n' -X POST "$API/pedidos" \
	-H 'Content-Type: application/json' \
	-d "{\"produtoId\": $PRODUTO_ID, \"quantidade\": 1}")

# Conta quantas compras deram certo e quantas foram recusadas
APROVADAS=$(echo "$RESULTADOS" | grep -c '^201$' || true)
RECUSADAS=$(echo "$RESULTADOS" | grep -c '^409$' || true)
OUTRAS=$((COMPRADORES - APROVADAS - RECUSADAS))
ESTOQUE_FINAL=$(curl -sf "$API/produtos/$PRODUTO_ID" | sed -n 's/.*"estoque":\([0-9]*\).*/\1/p')

echo
echo "Estoque inicial:      $ESTOQUE"
echo "Compras disparadas:   $COMPRADORES"
echo "Aprovadas (201):      $APROVADAS"
echo "Recusadas (409):      $RECUSADAS"
[ "$OUTRAS" -gt 0 ] && echo "Outras respostas:     $OUTRAS"
echo "Estoque final:        $ESTOQUE_FINAL"
echo

if [ "$APROVADAS" -eq "$ESTOQUE" ] && [ "$ESTOQUE_FINAL" -eq 0 ] && [ "$OUTRAS" -eq 0 ]; then
	echo "OK: exatamente $ESTOQUE vendas, nenhuma acima do estoque."
else
	echo "FALHA: o resultado não bate com o estoque."
	exit 1
fi
