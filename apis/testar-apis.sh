#!/bin/bash
# Smoke test das APIs da ATV V. Imprime só o que divergiu.
# Pré-requisito: automanager (8080) e as APIs 8081 a 8085 no ar, com o automanager recém-reiniciado.
A=http://localhost:8080; C=http://localhost:8081; F=http://localhost:8082
K=http://localhost:8083; V=http://localhost:8084; U=http://localhost:8085
J='Content-Type: application/json'; HOJE=$(date +%F)
tk(){ curl -s -X POST $A/login -H "$J" -d "{\"nomeUsuario\":\"$1\",\"senha\":\"123456\"}" | sed 's/.*"token":"\([^"]*\)".*/\1/'; }
TA=$(tk admin); TV=$(tk dompedrofuncionario); TC=$(tk dompedrocliente)
if [ ${#TA} -lt 100 ]; then echo "Login falhou: o automanager está no ar?"; exit 1; fi
st(){ curl -s -o /dev/null -w '%{http_code}' -H "Authorization: Bearer $1" "$2"; }
sem(){ curl -s -o /dev/null -w '%{http_code}' "$1"; }
get(){ curl -s -H "Authorization: Bearer $TA" "$1"; }
cont(){ grep -o "$1" | wc -l | tr -d ' '; }
TOTAL=0; FALHAS=0
chk(){ TOTAL=$((TOTAL+1)); if [ "$2" != "$3" ]; then FALHAS=$((FALHAS+1)); echo "DIVERGIU $1 $4 (esp. $2): $3"; fi; }
R_C=$(get $C/empresa/1/clientes); R_F=$(get $F/empresa/1/funcionarios); R_K=$(get $K/empresa/1/catalogo)
R_V=$(get $V/empresa/1/vendas); R_U=$(get $U/empresa/1/veiculos)
chk T179 200 "$(st $TA $C/empresa/1/clientes)" "admin lista os clientes"
chk T180 200 "$(st $TV $C/empresa/1/clientes)" "vendedor lista os clientes"
chk T181 403 "$(st $TC $C/empresa/1/clientes)" "cliente não lista (403 do automanager repassado)"
chk T182 404 "$(st $TA $C/empresa/999/clientes)" "empresa inexistente"
chk T183 401 "$(sem $C/empresa/1/clientes)" "sem token"
chk T184 401 "$(st ${TA}x $C/empresa/1/clientes)" "token adulterado"
chk T185 0 "$(echo "$R_C" | cont credenciais)" "resposta sem credenciais"
chk T186 0 "$(echo "$R_C" | cont href)" "resposta sem links internos"
chk T187 0 "$(echo "$R_C" | cont FORNECEDOR)" "só perfil CLIENTE (sem fornecedor)"
chk T188 1 "$(echo "$R_C" | cont CLIENTE)" "cliente do Runner presente"
chk T189 200 "$(st $TA $F/empresa/1/funcionarios)" "admin lista os funcionários"
chk T190 401 "$(sem $F/empresa/1/funcionarios)" "sem token"
chk T191 403 "$(st $TC $F/empresa/1/funcionarios)" "cliente sem acesso"
chk T192 404 "$(st $TA $F/empresa/999/funcionarios)" "empresa inexistente"
chk T193 0 "$(echo "$R_F" | cont credenciais)" "resposta sem credenciais"
chk T194 0 "$(echo "$R_F" | cont href)" "resposta sem links internos"
chk T195 1 "$(echo "$R_F" | cont VENDEDOR)" "vendedor presente"
chk T196 1 "$(echo "$R_F" | cont GERENTE)" "gerente presente"
chk T197 0 "$(echo "$R_F" | cont CLIENTE)" "cliente fora da lista"
chk T198 200 "$(st $TA $K/empresa/1/catalogo)" "admin consulta o catálogo"
chk T199 200 "$(st $TV $K/empresa/1/catalogo)" "vendedor consulta o catálogo"
chk T200 403 "$(st $TC $K/empresa/1/catalogo)" "cliente sem acesso"
chk T201 401 "$(sem $K/empresa/1/catalogo)" "sem token"
chk T202 404 "$(st $TA $K/empresa/999/catalogo)" "empresa inexistente"
chk T203 0 "$(echo "$R_K" | cont href)" "resposta sem links internos"
chk T204 1 "$(echo "$R_K" | cont '"mercadorias":')" "lista de mercadorias presente"
chk T205 2 "$(echo "$R_K" | grep -o '"servicos".*' | cont '"cadastro"')" "os 2 serviços do Runner com data de cadastro"
chk T206 200 "$(st $TA $V/empresa/1/vendas)" "admin lista as vendas"
chk T207 200 "$(st $TV $V/empresa/1/vendas)" "vendedor lista as suas vendas"
chk T208 200 "$(st $TC $V/empresa/1/vendas)" "cliente lista as suas vendas"
chk T209 401 "$(sem $V/empresa/1/vendas)" "sem token"
chk T210 404 "$(st $TA $V/empresa/999/vendas)" "empresa inexistente"
chk T211 400 "$(st $TA "$V/empresa/1/vendas?inicio=abc")" "data fora do formato"
chk T212 400 "$(st $TA "$V/empresa/1/vendas?inicio=2030-01-02&fim=2030-01-01")" "inicio depois de fim"
chk T213 2 "$(echo "$R_V" | cont '"identificacao"')" "2 vendas do Runner"
chk T214 0 "$(echo "$R_V" | cont href)" "resposta sem links internos"
chk T215 0 "$(echo "$R_V" | cont credenciais)" "resposta sem credenciais"
chk T216 2 "$(get "$V/empresa/1/vendas?inicio=$HOJE&fim=$HOJE" | cont '"identificacao"')" "período de hoje inclui as 2 vendas"
chk T217 0 "$(get "$V/empresa/1/vendas?inicio=2030-01-01" | cont '"identificacao"')" "período futuro vazio"
chk T218 0 "$(get "$V/empresa/1/vendas?fim=2000-01-01" | cont '"identificacao"')" "período passado vazio"
chk T219 200 "$(st $TA $U/empresa/1/veiculos)" "admin lista os veículos atendidos"
chk T220 401 "$(sem $U/empresa/1/veiculos)" "sem token"
chk T221 404 "$(st $TA $U/empresa/999/veiculos)" "404 da API vendas repassado"
chk T222 400 "$(st $TA "$U/empresa/1/veiculos?fim=xyz")" "data fora do formato"
chk T223 1 "$(echo "$R_U" | cont '"placa"')" "1 veículo distinto"
chk T224 1 "$(echo "$R_U" | cont '"atendimentos":2')" "veículo com 2 atendimentos"
chk T225 0 "$(echo "$R_U" | cont href)" "resposta sem links internos"
chk T226 "[]" "$(get "$U/empresa/1/veiculos?inicio=2030-01-01")" "período futuro devolve lista vazia"
echo "$((TOTAL-FALHAS))/$TOTAL aprovados"
