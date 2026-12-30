# Fluxo de Conexão e Ferramentas do Modo Clássico (PausaNet)

Este plano adiciona o ciclo completo de conexão ao **Modo Clássico** do PausaNet: ao escolher um servidor (ou tocar no botão de ligar), o app solicita a VPN local real do Android **sem exibir botão flutuante**, mostra uma animação de conexão com barra laranja, abre o aviso promocional demonstrativo pós-conexão e permanece na tela conectada com cronômetro, bandeira do país selecionado e acesso funcional às telas **Estatístico** e **Tunelamento Dividido**.

## User Review & Critical Decisions

> [!IMPORTANT]
> Todos os elementos riscados em azul nas capturas foram substituídos conforme pedido: **nenhum mascote de coelho** (mantendo apenas o emblema geométrico próprio do **PausaNet**) e **avisos claros de demonstração local** no lugar de textos de cobrança do Google Play ou afirmações de servidor remoto.

- **Sem botão flutuante no Modo Clássico**: Ao escolher um servidor ou ligar no Modo Clássico, apenas a VPN local em modo de espera é ativada — a bolha flutuante nunca é iniciada nessa tela.
- **Aviso pós-conexão demonstrativo**: O botão *Experimente o Premium de Graça* fecha o aviso e mostra o feedback **"Tu eres premium"** (com aviso honesto de interface demonstrativa, sem cobrança nem menção ao Google Play).
- **Ferramentas Rápidas reais + rótulo demonstrativo**:
  - **Estatístico** exibe o aviso de demonstração no topo, velocidades reais em tempo real do túnel local (`Transferir` / `Carregar`), duração da sessão ao vivo, IP local honesto (`10.215.173.1`) e gráfico semanal.
  - **Tunelamento Dividido** exibe a lista real de aplicativos instalados no aparelho com interruptores laranja sincronizados diretamente com os apps selecionados do PausaNet.

## 1. Overview & Core Concept

- **O que faz**: Transforma o Modo Clássico em um fluxo completo e navegável de conexão VPN local (Desconectado → Conectando → Aviso Demonstrativo → Conectado), com bandeira circular do país selecionado sempre visível e duas ferramentas acessíveis na tela conectada e no menu lateral.
- **Público e contexto**: Usuário do PausaNet que deseja testar e utilizar a interface clara em laranja e azul/índigo, com acesso rápido ao modo avançado escuro via **≡ → Sobre**.
- **Principal ganho**: Fluxo contínuo com feedback visual imediato, sem bolha flutuante indesejada no modo clássico, e controles de apps realmente integrados ao motor local.

## 2. User Experience & Visual Design

### Fluxos Principais

1. **Início (Desconectado)**:
   - Barra laranja no topo, fundo branco com balão *"Toque para ligar"* e emblema próprio do PausaNet (sem coelho), curva índigo inferior.
   - Botão de servidor exibe **"⚡ Servidor mais rápido ›"** no automático ou a **bandeira circular + Cidade (SIGLA) ›** (ex.: bandeira do Reino Unido + `London (GB) ›`) quando um país foi escolhido.
2. **Ao escolher um servidor ou tocar no botão ligar**:
   - Fecha a lista de servidores imediatamente e solicita a permissão de VPN local do Android (se ainda não concedida).
   - Ativa o serviço local em modo de espera **sem abrir bolha flutuante**.
   - Exibe a tela **Conectando** por cerca de **2 segundos**: balão azul-claro (`PausaNet está encontrando o servidor mais rápido...` ou `Conectando a London (GB)...`), emblema animado no centro (sem coelho) e barra de progresso horizontal laranja avançando sobre o painel índigo.
3. **Aviso Pós-Conexão (Demonstrativo)**:
   - Assim que a conexão termina, abre o cartão em tela cheia com topo índigo ilustrado (formas geométricas limpas, sem coelho) e botão `×` no canto superior direito.
   - Lista de destaques com check laranja (*Sem anúncios*, *Velocidades Ultra-Rápidas*, *Rede Global de Servidores*, *Conecte-se a 10 dispositivos*), seletores laranja **1 MÊS** (`R$ 61,99/mês`) e **1 ANO** (`R$ 314,99/ano`, selo `POUPE 58%`, `R$ 26,25/mês`), botão índigo **Experimente o Premium de Graça** e rodapé honesto: *"Interface demonstrativa local. Nenhuma cobrança é realizada."*
   - Tocar em `×` fecha e vai para a tela Conectado; tocar no botão fecha, vai para Conectado e mostra **"Tu eres premium"**.
4. **Tela Conectado**:
   - Topo e curva em **índigo** com ícone de escudo sutil atrás do emblema do PausaNet (sem coelho), **cronômetro ao vivo** (`00:00:00`) e botão em pílula **Desligar**.
   - Cartão branco sobreposto na curva exibindo a **bandeira circular + País + Cidade + ›** (toque abre a lista de servidores novamente).
   - Cartão de avaliação interativo com 5 estrelas (salva estado visual localmente).
   - Seção **Ferramentas Rápidas**: banner demonstrativo *"Apenas 24 horas"* (com contagem regressiva decorativa; toque abre a tela Gold Plan) e dois cartões lado a lado: **Estatístico** e **Tunelamento Dividido**.
5. **Tela Estatístico**:
   - Barra laranja (`← Estatístico`) seguida pelo aviso de demonstração local substituindo o texto riscado em azul.
   - Cartões **Transferir** e **Carregar** em tempo real (`0 B/s` ou taxa local formatada), linhas **Servidor** (com bandeira circular), **IP local** (`10.215.173.1`), **Duração** ao vivo e **Dados transferidos**.
   - Seção **Dados protegidos** com selo verde e gráfico de barras semanal (`Dom` a `Sáb`), mais seção **Tempo de proteção**.
6. **Tela Tunelamento Dividido**:
   - Barra laranja (`← Tunelamento Dividido`) com ícone de busca expansível em tempo real.
   - Linha **Modo** (*Rotear via VPN*) e lista real dos aplicativos instalados no aparelho com ícone, nome e interruptor laranja sincronizado com a seleção salva no PausaNet.

### Identidade Visual e Tema

- **Direção estética**: Interface clara e energética inspirada em aplicativos utilitários clássicos, usando fontes locais arredondadas e limpas (`Plus Jakarta Sans` e `Inter`) já embutidas no projeto.
- **Paleta**: Laranja principal (`#FF6A3D`), Índigo profundo (`#414FA5` / `#33408C`), Branco puro (`#FFFFFF`), Cinza de apoio (`#F5F6FA`), Verde de status (`#16A34A`) e Dourado suave (`#F5B700`).
- **Acessibilidade e responsividade**: Áreas de toque mínimas de `48.dp`, contraste claro sobre índigo e branco, descrições de acessibilidade em todos os ícones e `BackHandler` consistente em todas as telas secundárias.

### Movimento e Feedback

- Barra de progresso laranja suave (~2 s) na etapa de conexão, pulso sutil no emblema do PausaNet, transição suave (`AnimatedVisibility` / `Crossfade`) entre os estados Desconectado, Conectando e Conectado, cronômetro atualizado a cada segundo enquanto a VPN local estiver ativa e snackbar `"Tu eres premium"` ao acionar o botão demonstrativo.

## 3. Key Product Decisions & Trade-Offs

- **VPN local em espera sem bolha flutuante**:
  - *Abordagem escolhida*: Reutilizar o modo de espera existente do serviço local, mantendo a sobreposição flutuante desativada no Modo Clássico.
  - *Por quê*: Atende exatamente ao teste solicitado pelo usuário sem poluir a tela com a bolha e sem duplicar serviços de VPN.
- **Textos honestos em vez de alegações de terceiros**:
  - *Abordagem escolhida*: Todas as áreas riscadas em azul (rodapé do aviso pós-conexão e aviso do topo em Estatístico) exibem claramente que se trata de uma interface demonstrativa local, e o IP exibido é o endereço local real da interface VPN (`10.215.173.1`).
  - *Alternativa descartada*: Copiar textos do Google Play, mascotes de terceiros ou IPs falsos de outros países.
- **Tunelamento Dividido realmente funcional**:
  - *Abordagem escolhida*: Conectar os interruptores laranja diretamente à lista de pacotes já persistida nas preferências do app.
  - *Por quê*: O usuário pode marcar/desmarcar apps reais tanto no Modo Clássico quanto no Modo Avançado sem perder a sincronização.

## 4. Technical Architecture & Data Strategy

### Diagrama de Fluxo e Componentes

```text
┌──────────────────────────────────────────────────────────┐
│                 MainActivity / MainViewModel             │
│  Prefs (DataStore)  │  InstalledApps  │  VPN Consent     │
└───────────┬───────────────────┬──────────────┬───────────┘
            │                   │              │
            ▼                   ▼              ▼
┌──────────────────────────────────────────────────────────┐
│                   ClassicModeScreen                      │
│  Estado visual: IDLE │ CONNECTING │ CONNECTED            │
│  Overlays:                                               │
│   ├─ ClassicServerListScreen (seleciona + inicia VPN)    │
│   ├─ ClassicPostConnectPromo (demo pós-conexão)          │
│   ├─ ClassicGoldScreen (Gold Plan)                       │
│   ├─ ClassicStatsScreen (estatísticas + gráfico)         │
│   └─ ClassicSplitTunnelScreen (apps reais + switch)      │
└───────────┬──────────────────────────────────────────────┘
            │ startStandbyVpn() (SEM overlay flutuante)
            ▼
┌──────────────────────────────────────────────────────────┐
│   OverlayControllerService (ACTION_START_STANDBY)        │
│   └─► NetPauseVpnService (túnel local 10.215.173.1)      │
│       └─► RuntimeStateHolder (taxa UP/DOWN e status)     │
└──────────────────────────────────────────────────────────┘
```

### Modelo de Estado e Persistência

- **Preferências existentes (DataStore)**: `classicModeEnabled`, `classicSelectedServerId`, `classicFavoriteServerIds` e `selectedPackages` (compartilhado com o **Tunelamento Dividido**).
- **Novo registro leve de sessão no runtime**: `connectedSinceMillis` e `sessionBytesTransferred` em `ServiceRuntimeState` / `RuntimeStateHolder` para alimentar o cronômetro `00:00:00` e os contadores da tela **Estatístico** em tempo real.
- **Transições de estado no Modo Clássico**:
  - `IDLE` → usuário escolhe servidor na lista ou toca ligar → dispara consentimento VPN (se necessário) → `CONNECTING` (animação de 2 s enquanto inicia VPN local em espera) → abre `ClassicPostConnectPromo` → ao fechar ou tocar no botão, entra em `CONNECTED`.
  - `CONNECTED` → tocar em **Desligar** encerra a VPN local e volta para `IDLE`.
  - Tocar no cartão do servidor conectado ou no chip com bandeira abre `ClassicServerListScreen`.
  - Menu **≡ → Sobre** continua desativando `classicModeEnabled` e retornando para o modo escuro avançado.
- **Reaproveitamento visual**: O componente circular de bandeiras e os utilitários de sigla de país (`GB`, `US`, `BR`, `CA`, etc.) serão compartilhados entre a lista de servidores, a tela inicial (chip `London (GB) ›`), o cartão conectado e a tela **Estatístico**.
