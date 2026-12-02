#!/usr/bin/env bash
set -euo pipefail
umask 077
cd "$(dirname "$0")/.."
if compgen -G "*.jks" > /dev/null || compgen -G "*.keystore" > /dev/null || [[ -e secrets.local.txt || -e secrets.local.json ]]; then echo 'Arquivos de assinatura já existentes. Não substitua a chave permanente.'; exit 1; fi
read -rs -p 'Senha permanente da chave (mín. 6 caracteres): ' PASS; echo
[[ ${#PASS} -ge 6 ]] || exit 1
export PASS
keytool -genkeypair -keystore uai-teclado.jks -storetype PKCS12 -storepass:env PASS -keypass:env PASS -alias uai-teclado -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=AL Sistemas, O=AL Sistemas, C=BR'
python3 - <<'PY'
import base64,json,os
from pathlib import Path
p=os.environ['PASS']; data={'KEYSTORE_BASE64':base64.b64encode(Path('uai-teclado.jks').read_bytes()).decode(),'KEYSTORE_PASSWORD':p,'KEY_ALIAS':'uai-teclado','KEY_PASSWORD':p}
Path('secrets.local.txt').write_text('\n'.join(f'{k}={v}' for k,v in data.items())+'\n')
Path('secrets.local.json').write_text(json.dumps(data,indent=2)+'\n')
PY
unset PASS
printf '%s\n' 'Guarde a chave e os secrets fora do GitHub. Cadastre os quatro valores em Settings > Secrets and variables > Actions.'
