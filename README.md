# VMAX Watch Lab

Módulo de diagnóstico para o **Zeblaze Btalk 3 Plus**, integrado ao exemplo Android do FitCloudPro. O laboratório foi usado para testar a conexão Bluetooth, consultar capacidades e enviar um alerta de demonstração. A integração com o VMAXTÉCNICO ainda está pendente.

Consulte o [registro dos testes e decisões](docs/RESULTADOS.md) para ver o que foi validado no relógio e o que falta confirmar.

## Preparação no Windows

Use Git, Python 3.10 ou superior, Android SDK 34 com Build Tools 34.0.0, JDK 17 para o Gradle e um JDK 8 disponível para o toolchain do exemplo. O Gradle Wrapper usa a versão 8.7.

```powershell
py -3 .\setup.py
```

O instalador clona o [FitCloudPro SDK Android](https://github.com/htangsmart/FitCloudPro-SDK-Android), seleciona a revisão `6031d10cd7f8c804cede89d3af42f8fca8908cf1` e aplica o módulo ao exemplo. Para usar um clone existente na mesma revisão, informe `--sdk-path`. O projeto VMAXTÉCNICO fica separado.

Abra `FitCloudPro-SDK-Android/sample` no Android Studio ou compile no PowerShell com os caminhos do Android SDK e dos JDKs configurados.

```powershell
$env:ANDROID_HOME = 'C:\caminho\Android\Sdk'
$env:JAVA_HOME = 'C:\caminho\jdk-17'
$env:VMAX_JDK8 = 'C:\caminho\jdk8'
Set-Location .\FitCloudPro-SDK-Android\sample
.\gradlew.bat :app:assembleDebug '-Porg.gradle.java.installations.fromEnv=VMAX_JDK8'
```

Na sessão de validação, o espelho Aliyun retornou HTTP 502 para o KSP. O build voltou a funcionar após priorizar o Maven Central no bloco `pluginManagement.repositories` de `sample/settings.gradle.kts`. O ajuste foi feito no clone local do SDK, que fica fora do Git deste projeto. O APK de debug fica em `app/build/outputs/apk/debug/app-debug.apk`.

## Uso no celular

1. Instale e abra o APK. O pacote Android é `com.topstep.fitcloud.sample2`.
2. Em **Device → Bind**, procure o relógio. Se ele já estiver pareado e não aparecer na busca, expanda **Other devices**. Durante o teste, feche outros apps que possam usar o Bluetooth do relógio.
3. Após conectar, abra **VMAX WATCH LAB • Diagnóstico**.
4. Use **Ler dispositivo** para consultar capacidades, mostradores e interface. Use **Ler informações da placa** para consultar os dados de produção que o relógio disponibilizar.
5. **Enviar alerta de teste** envia o título VMAXNET e o texto Rede normal ao relógio conectado.
6. **Consultar atualização oficial** exige confirmação e pode enviar informações de hardware e interface ao serviço FitCloud. A função consulta a disponibilidade do pacote.

O módulo usa o vínculo mantido pelo exemplo oficial. O menu original inclui operações como reset e DFU. As funções do laboratório consultam dados e enviam o alerta solicitado.

## Arquivos

- `overlay/VmaxWatchLabDialog.kt` contém a interface e as consultas do laboratório.
- `setup.py` e `setup.ps1` preparam o exemplo oficial.
- `dados-btalk3-plus.json` registra as leituras iniciais do nRF Connect.
- `tools/inspect_ota.py` interpreta offline tabelas de versões e tamanhos de seções.
- `tests/test_lab.py` verifica o instalador, as tabelas e a ausência de chamadas explícitas de DFU ou gravação de configurações no módulo.

```powershell
py -3 -m unittest discover -s tests -v
py -3 tools/inspect_ota.py
```

As cópias do SDK, os APKs e os mostradores usados nos ensaios ficam fora deste repositório.
