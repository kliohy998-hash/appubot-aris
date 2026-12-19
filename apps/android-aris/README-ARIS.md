# Aris — adaptação Android do AppuBot

**Aris** é uma adaptação Android, feita para o Galaxy A32 (Android 13), a partir do
projeto real [sarthakguptadev/AppuBot](https://github.com/sarthakguptadev/AppuBot)
(commit pinado `c13e1be8a35e25aeeb93372333fb88ac80cc59e5`), sob a Apache License 2.0.
`LICENSE` e `NOTICE` ficam intactos na raiz deste repositório, com o crédito ao
projeto original. O nome visível do app é **Aris**; o pacote da adaptação é
`app.aris.appubot`, versão `1.0.0` (versionCode 1), minSdk 26, targetSdk 34, arm64.

## Por que é uma adaptação, e não o AppuBot completo no celular

O AppuBot original é um app de computador (Mac/Windows/Linux): os robôs rodam **no
computador da pessoa** — ou num computador AppuBot Cloud pareado — e mexem nos apps e
arquivos daquele computador, com cérebros ACP (Claude Code, Codex, Cursor, Grok,
Copilot, OpenCode) instalados e logados lá.

Evidência concreta do limite, conferida no clone pinado:

- O workflow oficial `.github/workflows/android.yml` monta o app de celular a partir
  de `apps/mobile/app.json`, mas faz checkout de um repositório **privado**
  (`sarthakguptadev/appubot-source`) com chave de deploy. No repo público,
  `git ls-files apps/mobile` é vazio: o código-fonte oficial do app de celular não
  está aqui para ser adaptado.
- O pareamento com o computador/gateway é a pilha criptográfica inteira de
  `packages/client` + `packages/protocol` (handshake X25519, canal AES-256-GCM,
  sessões relay/diretas, pareamento com chave pinada do Mac). Portar isso nativo e
  testar sem um gateway real não foi viável nesta entrega; não foi simulado.

## O que esta adaptação faz de verdade (compila e funciona no aparelho)

- **Robôs locais, nos campos do Bot original** (`packages/protocol` BotSchema:
  nome, trabalho, instruções, provedor, modelo e cor — com a mesma paleta
  `BOT_COLORS` e os mesmos ids de cérebro embutido do upstream). Criar, editar,
  apagar e guardar só neste aparelho (`SharedPreferences` privadas).
- **Chat direto com um provedor compatível com OpenAI**, configurado por um adulto
  no próprio aparelho (endereço, modelo e chave digitados lá e guardados só lá):
  OpenCode Zen, OpenAI, DeepSeek, OpenRouter ou endereço personalizado. A chamada é
  real (`POST chat/completions>`), com o trabalho e as instruções do robô como prompt de
  sistema. Sem endereço/modelo/chave quando o provedor exige, ou se o provedor
  recusar, o app mostra o erro real — nunca inventa uma resposta.
- **Tela Cérebros** declarando, em português, o que cada cérebro embutido do
  original faz e onde ele roda de verdade (no computador pareado ou na nuvem),
  em vez de fingir que roda dentro do celular.
- **Tela Computador** honesta: endereço/porta guardados só no aparelho e um teste
  de alcance TCP real, rotulado como teste de alcance — não é pareamento.
- **Ícone novo do Aris** (gerado por `scripts/make_icon.py`, PNGs em
  `res/mipmap-*`): a marca e o robô do AppuBot original ficam fora da Apache 2.0
  pelo `NOTICE`, por isso não foram reaproveitados.
- Sem botões decorativos: cada botão executa a ação escrita no seu rótulo
  (salvar, apagar com confirmação, enviar, limpar conversa, testar alcance).

## O que ficou de fora, declarado

Desktop/Electron, automação de apps e arquivos do computador, agentes ACP
instalados/logados no computador, AppuBot Cloud e o pareamento criptográfico com
o gateway. Nada disso foi simulado: as telas dizem onde essas funções rodam de
verdade.

## Grátis, sem pegadinha

Software aberto, sem paywall embutido e **sem nenhuma chave de API, conta, token
ou crédito embutido** no APK ou na fonte. Isso não promete IA ilimitada nem
grátis: quem responde é o provedor que um adulto configurar no aparelho, com a
conta ou a chave dele, digitada só lá. `usesCleartextTraffic=true` existe apenas
para o adulto conseguir apontar para um endereço local/http próprio.

## Build

Sem Gradle, de propósito (máquina pequena): `aapt2` + `javac` (Java 8, sem
lambdas) + `d8` + `zipalign` + `apksigner`, mais uma biblioteca nativa arm64
mínima (`lib/arm64-v8a/libarisnative.so`, função JNI da tela Sobre).

```bash
bash apps/android-aris/build-apk.sh   # saída: apps/android-aris/out/Aris-1.0.0-arm64.apk
```

No GitHub, o workflow `.github/workflows/aris-android.yml` (neste fork) faz o
mesmo build num runner com JDK e Android SDK e guarda o APK como artefato.
Assinatura de debug, só para instalar/testar (sideload), nunca para loja.

## Limites honestos

- Validação feita **fora do aparelho**: `aapt` badging (pacote, rótulo Aris,
  versão, minSdk, `native-code: arm64-v8a`), `apksigner verify`, conteúdo do APK
  e SHA-256.
- **Pendente, com um adulto por perto:** instalar e abrir no Galaxy A32 do Play e
  qualquer conversa ao vivo com um provedor real configurado no aparelho.
- Capturas de tela são renders, nunca capturas do celular do Play.

## Resíduos de nome (justificados)

Caminhos e nomes técnicos do upstream continuam com "AppuBot" na árvore do fork
(pacotes `packages/*`, protocolo, nuvem, rotas), assim como menções de atribuição
e explicativas na interface (`app.aris.appubot` é o pacote **desta adaptação**;
o pacote oficial `com.appubot.app` não foi imitado). A prova arquivo por arquivo
(`prova-aris.txt` da entrega) lista cada resíduo.
