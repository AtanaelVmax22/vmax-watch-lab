package com.topstep.fitcloud.sample2.ui

import android.app.Dialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatDialogFragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.topstep.fitcloud.sample2.di.Injector
import com.topstep.fitcloud.sample2.model.device.ConnectorState
import com.topstep.fitcloud.sample2.model.version.hardwareInfoDisplay
import com.topstep.fitcloud.sdk.v2.model.config.FcDeviceInfo
import com.topstep.fitcloud.sdk.v2.model.message.FcNotificationType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withTimeout
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * VMAX Watch Lab — extensão local do exemplo oficial FitCloudPro.
 * Consulta dados e envia uma notificação de teste sob demanda.
 * O pareamento e a sincronização originais do exemplo continuam a cargo do SDK.
 */
class VmaxWatchLabDialog : AppCompatDialogFragment() {
    private val deviceManager = Injector.getDeviceManager()
    private var task: Job? = null
    private var lastReport: String = ""
    private lateinit var status: TextView
    private lateinit var report: TextView
    private lateinit var readButton: Button
    private lateinit var upgradeButton: Button
    private lateinit var copyButton: Button
    private lateinit var shareButton: Button

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val context = requireContext()
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(12))
            background = round(0xFF100D17.toInt(), 20f)
        }
        root.addView(text("VMAX WATCH LAB", 24f, 0xFFF7F4FF.toInt(), true))
        root.addView(text("Diagnóstico Bluetooth • FitCloudPro", 12f, 0xFFBAA5EB.toInt()))
        status = text("Conecte o relógio no menu Device do SDK.", 14f, 0xFFFFAF63.toInt()).apply {
            setPadding(0, dp(12), 0, dp(12))
        }
        root.addView(status)
        readButton = actionButton("Ler dispositivo", 0xFF7542C8.toInt())
        upgradeButton = actionButton("Consultar atualização oficial", 0xFF30223F.toInt())
        root.addView(readButton)
        root.addView(upgradeButton)
        root.addView(actionButton("Ler informações da placa", 0xFF30223F.toInt()).apply {
            setOnClickListener { start(false, boardOnly = true) }
        })
        root.addView(actionButton("Enviar alerta de teste", 0xFF30223F.toInt()).apply {
            setOnClickListener { sendTestNotification() }
        })
        root.addView(text("RELATÓRIO", 12f, 0xFFBAA5EB.toInt(), true).apply {
            setPadding(0, dp(12), 0, dp(6))
        })
        report = text("Nenhum dado coletado. A leitura inicial não envia o relatório a nenhum servidor.", 13f, 0xFFE4DDEF.toInt()).apply {
            typeface = Typeface.MONOSPACE
            setTextIsSelectable(true)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = round(0xFF1B1625.toInt(), 12f)
        }
        root.addView(ScrollView(context).apply {
            isFillViewport = false
            addView(report, ViewGroup.LayoutParams(-1, -2))
        }, LinearLayout.LayoutParams(-1, dp(224)))
        val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        copyButton = actionButton("Copiar", 0xFF30223F.toInt())
        shareButton = actionButton("Compartilhar", 0xFF30223F.toInt())
        row.addView(copyButton, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(shareButton, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(8) })
        root.addView(row)
        root.addView(text("Nenhuma atualização será instalada por este módulo.", 11f, 0xFFA59BB8.toInt()).apply {
            setPadding(0, dp(6), 0, 0)
        })

        readButton.setOnClickListener { start(false) }
        upgradeButton.setOnClickListener {
            MaterialAlertDialogBuilder(context)
                .setTitle("Consultar servidor oficial?")
                .setMessage("A consulta pode enviar a identificação do hardware e a versão da interface ao serviço FitCloud. Não baixa nem instala firmware.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Consultar") { _, _ -> start(true) }
                .show()
        }
        copyButton.setOnClickListener {
            if (lastReport.isNotBlank()) {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("VMAX Watch Lab", lastReport))
                Toast.makeText(context, "Relatório copiado", Toast.LENGTH_SHORT).show()
            }
        }
        shareButton.setOnClickListener {
            if (lastReport.isNotBlank()) {
                startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, lastReport)
                }, "Compartilhar relatório"))
            }
        }
        updateControls(false)
        return MaterialAlertDialogBuilder(context)
            .setView(root)
            .setNegativeButton("Fechar", null)
            .create()
    }

    private fun sendTestNotification() {
        if (task?.isActive == true) return
        if (deviceManager.flowState.value != ConnectorState.CONNECTED) {
            status.text = "Relógio desconectado. Volte ao menu Device e conecte."
            return
        }
        updateControls(true)
        status.text = "Enviando alerta de teste…"
        task = lifecycleScope.launch {
            try {
                withTimeout(15000L) {
                    deviceManager.fcSDK.connector.messageFeature()
                        .sendNotification(FcNotificationType.OTHERS_APP, "VMAXNET", "Rede normal")
                        .await()
                }
                status.text = "Alerta enviado. Confira a tela do relógio."
            } catch (timeout: TimeoutCancellationException) {
                status.text = "O envio não respondeu em 15 s."
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                status.text = "Falha no envio: ${error.javaClass.simpleName}"
            } finally {
                updateControls(false)
            }
        }
    }

    private fun start(checkUpdate: Boolean, boardOnly: Boolean = false) {
        if (task?.isActive == true) return
        if (deviceManager.flowState.value != ConnectorState.CONNECTED) {
            status.text = "Relógio desconectado. Volte ao menu Device e conecte."
            return
        }
        updateControls(true)
        status.text = when {
            boardOnly -> "Lendo informações da placa…"
            checkUpdate -> "Consultando atualização oficial…"
            else -> "Lendo informações do relógio…"
        }
        task = lifecycleScope.launch {
            try {
                lastReport = if (boardOnly) {
                    collectBoardReport()
                } else {
                    collectReport(checkUpdate) { progress -> status.text = progress }
                }
                report.text = lastReport
                status.text = "Consulta concluída. Confira os resultados individuais."
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (e: Exception) {
                status.text = "Falha de diagnóstico: ${e.javaClass.simpleName}"
            } finally {
                updateControls(false)
            }
        }
    }

    private suspend fun collectBoardReport(): String {
        val result = StringBuilder()
        val info = deviceManager.configFeature.getDeviceInfo()
        appendBoardIdentity(result, info)
        query(result, "DADOS DE PRODUÇÃO DO SDK") {
            deviceManager.fcSDK.connector.productionFeature().requestAssistInfo().await().toString()
        }
        return result.toString()
    }

    private fun appendBoardIdentity(result: StringBuilder, info: FcDeviceInfo) {
        result.appendLine("INFORMAÇÕES DA PLACA")
        result.appendLine("Versão: ${info.hardwareInfoDisplay()}")
        result.appendLine("Família de chip indicada pelo SDK: ${info.getIcType()}")
        result.appendLine()
    }

    private suspend fun collectReport(checkUpdate: Boolean, progress: (String) -> Unit): String {
        val result = StringBuilder()
        result.appendLine("VMAX WATCH LAB v0.1")
        result.appendLine("Data: " + SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.US).format(Date()))
        result.appendLine("Modo: consulta, sem DFU")
        result.appendLine()
        val info = deviceManager.configFeature.getDeviceInfo()
        result.appendLine("DISPOSITIVO")
        result.appendLine("Nome: ${deviceManager.flowDevice.value?.name ?: "(sem nome)"}")
        result.appendLine("Estado: ${deviceManager.flowState.value}")
        result.appendLine("Versão: ${info.hardwareInfoDisplay()}")
        result.appendLine("HardwareInfo (SDK): ${info}")
        if (info.isSimulated()) {
            result.appendLine("ATENÇÃO: dados simulados/indisponíveis. Reconecte e repita.")
            return result.toString()
        }
        result.appendLine("Chip exato: não confirmado; exige evidência adicional.")
        result.appendLine()

        fun yesNo(value: Boolean) = if (value) "SIM" else "NÃO"
        val dialSupported = info.isSupportFeature(FcDeviceInfo.Feature.DIAL_PUSH)
        val cardsSupported = info.isSupportFeature(FcDeviceInfo.Feature.CUSTOM_CARD)
        result.appendLine("RECURSOS INFORMADOS PELO SDK")
        result.appendLine("DIAL_PUSH (mostradores): ${yesNo(dialSupported)}")
        result.appendLine("DIAL_COMPONENT: ${yesNo(info.isSupportFeature(FcDeviceInfo.Feature.DIAL_COMPONENT))}")
        result.appendLine("GUI (layout gráfico): ${yesNo(info.isSupportFeature(FcDeviceInfo.Feature.GUI))}")
        result.appendLine("CUSTOM_CARD (cartões de texto): ${yesNo(cardsSupported)}")
        result.appendLine("SPORT_PUSH: ${yesNo(info.isSupportFeature(FcDeviceInfo.Feature.SPORT_PUSH))}")
        result.appendLine("GAME_PUSH: ${yesNo(info.isSupportFeature(FcDeviceInfo.Feature.GAME_PUSH))}")
        result.appendLine()
        deviceManager.flowBattery.value?.let { result.appendLine("Bateria consultada pelo SDK: ${it.percentage}%") }
        result.appendLine()

        if (dialSupported) {
            progress("Consultando formatos e espaços de mostrador…")
            query(result, "MOSTRADORES") {
                val dial = deviceManager.settingsFeature.requestDialPushInfo().await()
                buildString {
                    appendLine("LCD (código SDK): ${dial.lcd}")
                    appendLine("Versão da ferramenta: ${dial.toolVersion}")
                    appendLine("Formato de tela: ${dial.shape}")
                    appendLine("Mostrador atual: ${dial.currentDialNum}")
                    appendLine("Posição atual: ${dial.currentPosition}")
                    val slots = dial.dialSpaces
                    appendLine("Espaços reportados: ${slots?.size ?: "não informado"}")
                    slots?.forEachIndexed { i, slot ->
                        appendLine("Espaço $i: número=${slot.dialNum}, tipo=${slot.dialType}")
                        val components = slot.components.orEmpty()
                        appendLine("  Componentes reportados: ${components.size}")
                        components.forEachIndexed { index, component ->
                            appendLine("  Componente $index: ${component.width}×${component.height}, estilo atual ${component.styleCurrent}, total ${component.styleCount}")
                        }
                    }
                }.trimEnd()
            }
        } else result.appendLine("MOSTRADORES: DIAL_PUSH não anunciado.\n")

        progress("Consultando versão de interface…")
        query(result, "INTERFACE") {
            val ui = deviceManager.settingsFeature.requestUiInfo().await()
            "Número: ${ui.uiNum}; serial: ${ui.uiSerial}"
        }

        if (cardsSupported) {
            progress("Consultando capacidade de cartões…")
            query(result, "CUSTOM CARD") {
                val cards = deviceManager.settingsFeature.requestCustomCards().await()
                "Limite de cartões: ${cards.countLimit}\nLimite de conteúdo: ${cards.contentLimit} bytes\nCartões existentes: ${cards.cards.size}\nConteúdo dos cartões preservado (não coletado)."
            }
        } else result.appendLine("CUSTOM CARD: não anunciado pelo firmware.\n")

        if (checkUpdate) {
            progress("Consultando o servidor oficial…")
            query(result, "ATUALIZAÇÃO OFICIAL") {
                val update = Injector.getVersionRepository().checkUpgrade()
                if (update == null) {
                    "Servidor não indicou atualização aplicável."
                } else buildString {
                    appendLine("Hardware: ${update.hardwareInfo}")
                    appendLine("Tipo: ${update.type}")
                    appendLine("Tamanho: ${update.size} bytes")
                    appendLine("URL informada: ${update.url}")
                    appendLine("Obrigatória: ${update.isForce}")
                    appendLine("Notas: ${update.remark ?: "não informadas"}")
                    appendLine("Apenas consulta: arquivo não baixado e não instalado.")
                }.trimEnd()
            }
        } else result.appendLine("ATUALIZAÇÃO: consulta de servidor não solicitada.\n")
        result.appendLine("Não confirma suporte a campos externos no mostrador.")
        result.appendLine("Nenhum comando de instalação, reset ou DFU foi emitido pelo laboratório.")
        return result.toString()
    }

    private suspend fun query(result: StringBuilder, name: String, block: suspend () -> String) {
        result.appendLine(name)
        try {
            if (deviceManager.flowState.value != ConnectorState.CONNECTED) {
                result.appendLine("Ignorado: relógio desconectado.")
            } else {
                result.appendLine(withTimeout(15000L) { block() })
            }
        } catch (timeout: TimeoutCancellationException) {
            result.appendLine("Tempo limite: dispositivo ou servidor não respondeu em 15 s.")
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (e: Exception) {
            result.appendLine("Falha: ${e.javaClass.simpleName}: ${e.message ?: "sem detalhes"}")
        }
        result.appendLine()
    }

    private fun updateControls(busy: Boolean) {
        readButton.isEnabled = !busy
        upgradeButton.isEnabled = !busy
        copyButton.isEnabled = !busy && lastReport.isNotBlank()
        shareButton.isEnabled = !busy && lastReport.isNotBlank()
    }
    override fun onDismiss(dialog: DialogInterface) {
        task?.cancel()
        super.onDismiss(dialog)
    }
    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(requireContext()).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }
    private fun actionButton(label: String, bg: Int) = Button(requireContext()).apply {
        text = label
        isAllCaps = false
        setTextColor(Color.WHITE)
        background = round(bg, 12f)
        minHeight = dp(44)
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(7) }
    }
    private fun round(color: Int, radius: Float) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius.toInt()).toFloat()
    }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()
}
