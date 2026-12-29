# Fitto Painel

App Android que mostra dados do carro em **selos flutuantes** sobre qualquer tela da multimídia **Fitto Nagoya NAG-09264**: tensão da bateria, velocidade, ACC (ignição), ré e luzes do carro.

A multimídia mede a tensão da própria alimentação (o MCU usa esse valor para desligar em tensão baixa ou alta) e recebe sinais do carro, como ACC, ré e luzes, mas a barra de status da Fitto não exibe nada disso. Este app lê esses valores e os mostra, sem root, sem ADB e sem adaptador OBD2. Inclui também uma tela de diagnóstico que mostra o que o MCU informa.

> Antes se chamava Fitto Voltage Overlay. O identificador do app mudou de `app.fittovoltage` para `app.fittopainel`, então o Android o trata como outro app: desinstale o antigo (**Tensão Fitto**) ao instalar este, senão os dois desenham selos ao mesmo tempo.

> Projeto não oficial, sem vínculo com a Fitto. Testado apenas no NAG-09264 (firmware `SYSTEM_SOFTWARE_15_NAG-09232_NAG-09264_NAG-09464`). Outros modelos ou versões de firmware podem não funcionar.

## O que faz

- Mostra a tensão (por exemplo `13.8 V`) em um selo flutuante, atualizado a cada segundo.
- O selo da tensão muda de cor conforme o valor:

  | Cor      | Faixa            |
  | -------- | ---------------- |
  | Laranja  | abaixo de 11,8 V |
  | Verde    | de 11,8 a 15 V   |
  | Vermelho | acima de 15 V    |
  | Cinza    | sem leitura      |

- Há cinco selos, cada um com tamanho e posição próprios:

  | Selo       | Quando aparece                                       |
  | ---------- | ---------------------------------------------------- |
  | Tensão     | sempre                                               |
  | Velocidade | sempre; mostra `-- km/h` sem GPS ou sem permissão    |
  | ACC        | só com o carro ligado (sinal de ignição do MCU)      |
  | RÉ         | só com a ré engatada (sinal de ré do MCU)            |
  | Luzes      | só com as luzes ligadas (sinal de luzes do MCU); mostra o ícone verde das lanternas |

  A velocidade vem do GPS do Android, e o app pede a permissão de localização ao ser aberto. No Android 10 ou mais novo é preciso escolher **Permitir o tempo todo**: sem isso o selo fica em `-- km/h` fora do app. Depois da permissão inicial, o app abre a tela dele nas configurações do Android para isso. ACC, ré e luzes vêm do MCU e só funcionam se o fio correspondente estiver ligado no carro; sem leitura, esses três selos ficam escondidos.
- Na tela de configurações há uma caixa para ativar ou desativar cada selo. A mudança vale na hora, sem reiniciar o selo, e fica salva. Um selo desativado não aparece mesmo quando a condição dele é atendida.
- **Tocar** em um selo abre as opções de tamanho, com os botões `-` e `+`. Tocar no selo de novo as fecha, e elas também saem sozinhas após 8 s sem uso. O tamanho vai de 12 a 72 sp e fica salvo por selo.
- **Segurar** um selo por 1 segundo abre a tela de configurações do app.
- **Arrastar** move o selo. A posição fica salva por selo.
- O app se atualiza pelas releases do GitHub (veja [Atualização](#atualização)).
- Os selos aparecem sozinhos ao abrir o app, após uma atualização e quando a multimídia liga, desde que a permissão de sobreposição esteja concedida. Não há botão para parar o serviço: para não ver nenhum selo, desmarque todos na tela de configurações.

## Instalação

1. Baixe o APK na página de [releases](../../releases) e copie-o para um pendrive.
2. No aparelho, abra o APK pelo gerenciador de arquivos (pode ser preciso permitir fontes desconhecidas).
3. Abra **Painel Fitto**. O app abre sozinho a tela do Android para a permissão de sobreposição; ative-a para o app. Se você sair sem ativar, feche e abra o app de novo para o pedido voltar.
4. Volte ao app: os selos aparecem sozinhos. Conceda também a permissão de localização, usada pelo selo de velocidade, e, na tela que o app abre em seguida, escolha **Permissões > Local > Permitir o tempo todo**.

A tela principal também mostra o valor bruto recebido do MCU e a mensagem de erro, se houver, o que ajuda no diagnóstico.

## Atualização

Com internet na multimídia, o app procura sozinho a release mais recente do GitHub:

- **Com os selos ativos**, a procura acontece assim que há internet (na hora, se já houver), de novo quando a conexão volta e a cada 6 h (em caso de falha, tenta de novo com espera crescente, de 1 a 30 min). Havendo versão nova, aparece um aviso na tela. Nada é baixado nem instalado sem você abrir o app.
- **Ao abrir a tela de configurações** (segurando um selo), a versão nova é baixada sozinha e o botão **Instalar** aparece.

A instalação sempre pede confirmação na tela do Android: um app comum não pode instalar em silêncio. Na primeira vez é preciso permitir que o Painel Fitto instale apps; depois de permitir, volte ao app e toque em **Instalar** de novo.

A atualização automática existe a partir da primeira versão que inclui este recurso; quem tem a 2.0.0 ou anterior precisa instalar essa versão manualmente.

### Publicar uma versão

O app só reconhece a atualização se a release:

- tiver a tag igual ao `versionName` (com ou sem `v`), maior que a versão instalada, com o `versionCode` também aumentado;
- não for rascunho nem pré-release e tiver o APK anexado;
- tiver o APK assinado com a **mesma chave** das anteriores. O APK usa a chave de debug (`~/.android/debug.keystore`) da máquina que compila: guarde uma cópia dela. Com outra chave, o Android recusa a atualização e é preciso desinstalar o app.

## Diagnóstico do MCU

O botão **Diagnóstico do MCU**, na tela principal, mostra ao vivo (a cada segundo) o que o MCU informa. É útil para descobrir quais sinais o seu carro realmente envia:

- ACC (ignição), marcha à ré, freio, luzes do carro, luz de fundo da tela, entrada AUX e perda de energia;
- tensão da bateria, modo e fonte de energia, motivo e origem da partida, modo de mídia e estado do volante;
- versão e tipo do MCU;
- velocidade do **GPS** do Android (não vem do MCU). O app pede a permissão de localização ao abrir a tela. O GPS parado oscila, então velocidades abaixo de 2 km/h aparecem como 0.

Todas são chamadas de leitura sem argumentos de `IMcuManager` (códigos 25 a 39 e 50); nada é enviado ao MCU. Ré, freio e luzes só mudam se o fio correspondente estiver ligado no chicote do carro. Os valores de modo e fonte de energia, motivo da partida, modo de mídia e estado do volante aparecem em bruto, porque a firmware não documenta o significado de cada número. Só a origem da partida tem os nomes conhecidos.

## Como funciona

A firmware da Fitto (plataforma IMT, RK3326, sistema real Android 11) tem um serviço próprio do MCU, `im_mcu_service`, com a interface `android.mcu.IMcuManager`. O método `getPowerVoltage()` devolve a tensão de alimentação medida pelo MCU.

As classes `android.mcu.*` são marcadas como API oculta bloqueada no Android 11, então não podem ser usadas por reflexão. O app refaz a chamada Binder à mão, com os valores extraídos da firmware oficial:

| Item                  | Valor                              |
| --------------------- | ---------------------------------- |
| Serviço               | `im_mcu_service`                   |
| Descritor da interface | `android.mcu.IMcuManager`         |
| Código da transação   | `32` (`TRANSACTION_getPowerVoltage`) |
| Retorno               | `int` lido com `Parcel.readInt()`  |

O serviço é obtido por `android.os.ServiceManager.getService` (API oculta da lista "unsupported", acessível com `targetSdk 28`). O serviço do MCU não verifica permissões e o SELinux da firmware está em modo permissivo, por isso um app comum consegue chamá-lo.

### Unidade da tensão

O código da firmware não documenta a unidade do inteiro (0,1 V, 0,01 V ou mV). Como uma bateria de 12 ou 24 V fica entre 6 e 36 V, os três intervalos possíveis (60–360, 600–3600 e 6000–36000) não se sobrepõem, e a unidade é deduzida pela magnitude. Valores fora desses intervalos são tratados como leitura inválida.

## Limitações

- O indicador é uma janela sobreposta, não um item da barra de status. A barra superior é desenhada pelo launcher da Fitto e não aceita itens novos sem alterar a firmware.
- Depende da permissão "Exibir sobre outros apps".
- Em firmwares diferentes, o nome do serviço, o descritor ou o código da transação podem mudar. Nesse caso a tela principal mostra o erro.
- O APK da release é de debug (assinado com a chave de debug), próprio para instalação manual.
- O launcher da Fitto reage mal a apps sem ícone: a tela inicial pisca enquanto o app está instalado. O app inclui um ícone por esse motivo.

## Compilar

Requisitos: JDK 17 e Android SDK com `platforms;android-30` e `build-tools`.

```sh
export ANDROID_HOME=/caminho/do/android-sdk
./gradlew testDebugUnitTest assembleDebug
```

O APK sai em `app/build/outputs/apk/debug/app-debug.apk`.

## Testes

Os testes unitários (JUnit 4, sem dispositivo) cobrem a lógica pura:

- `VoltageParserTest`: dedução da unidade, limites, formatação e níveis de cor.
- `ReadingTest`: conversão da leitura, falhas e comparação do que é exibido.
- `TextSizeScaleTest`: limites e passo do tamanho do texto.
- `DragTrackerTest`: posição do selo ao arrastar.
- `PressTrackerTest`: diferença entre toque, segurar e arrastar.
- `McuSignalTest`: códigos dos sinais do MCU e descrição dos valores.
- `DiagnosticsReaderTest`: leitura de todos os sinais, com falha isolada em cada um.
- `DiagnosticsFormatterTest`: texto da tela de diagnóstico.
- `GpsSpeedFormatterTest`: conversão e descrição da velocidade do GPS.
- `VehicleStateTest`: quando os selos de ACC, ré e luzes aparecem e a leitura dos três sinais.
- `BadgeVisibilityTest`: quando cada selo aparece, combinando a opção ativada e o estado do carro.
- `PrefKeysTest`: chaves das preferências de cada selo, sem repetição entre eles.
- `VersionTest`: comparação de versões.
- `ReleaseParserTest`: leitura da resposta do GitHub sobre a release.
- `UpdateScheduleTest`: intervalos entre as procuras por atualização.
- `InternetStateTest`: detecção do momento em que a internet fica disponível.
- `UpdateClientTest`: consulta e download, com verificação de tamanho e SHA-256.
- `BootReceiverTest`: eventos que abrem os selos.
- `LocationAccessTest`: qual permissão de localização ainda falta pedir.

```sh
./gradlew testDebugUnitTest
```

O acesso ao serviço do MCU, o overlay, os gestos e a instalação do APK dependem do aparelho e não têm teste automatizado.

## Estrutura

Escrito em Kotlin.

```text
app/src/main/kotlin/app/fittopainel/
  McuTransport.kt       leitura de valores do MCU por código
  McuClient.kt          chamada Binder ao im_mcu_service
  McuVoltageSource.kt   leitura da tensão (código 32)
  McuSignal.kt          sinais do MCU, códigos e descrição dos valores
  DiagnosticsReader.kt  lê todos os sinais, isolando as falhas
  DiagnosticsFormatter.kt  texto da tela de diagnóstico
  DiagnosticsActivity.kt   tela de diagnóstico do MCU
  SignalReading.kt      resultado da leitura de um sinal
  GpsTracker.kt         velocidade do GPS
  GpsStatus.kt          situação da leitura do GPS
  LocationAccess.kt     permissão de localização que falta pedir
  GpsSpeedFormatter.kt  conversão e texto da velocidade
  Poller.kt             leitura periódica em thread de fundo
  VoltagePoller.kt      Poller da tensão
  OverlayService.kt     liga os selos e as fontes de dados
  Badge.kt              um selo flutuante: janela, gestos, zoom e arrastar
  BadgeId.kt            os cinco selos e a posição inicial de cada um
  BadgeVisibility.kt    decide quando cada selo aparece
  PrefKeys.kt           chaves das preferências por selo
  VehicleState.kt       ACC, ré e luzes, e quando seus selos aparecem
  VehicleStateReader.kt lê ACC, ré e luzes do MCU
  DragTracker.kt        posição do selo ao arrastar
  PressTracker.kt       decide entre toque e segurar
  MainActivity.kt       configurações: caixas dos selos, permissões e acesso ao diagnóstico
  BootReceiver.kt       abre os selos ao ligar a multimídia
  VoltageParser.kt      unidade, formatação e níveis
  Reading.kt            resultado de uma leitura
  TextSizeScale.kt      regras do tamanho do texto
  Prefs.kt              preferências por selo (ativado, posição e tamanho)
  AppVersion.kt         versão instalada
  Version.kt            comparação de versões
  Release.kt            dados do APK de uma release
  ReleaseParser.kt      interpreta a resposta do GitHub
  UpdateClient.kt       consulta a release e baixa o APK
  UpdateSchedule.kt     intervalos entre as procuras
  UpdateWatcher.kt      procura durante o serviço
  InternetState.kt      detecta quando a internet fica disponível
  UpdatePanel.kt        atualização na tela de configurações
  ApkInstaller.kt       entrega o APK ao instalador do Android
  InstallReceiver.kt    confirmação e falhas da instalação
```

## Licença

Distribuído sob a [licença MIT](LICENSE).
