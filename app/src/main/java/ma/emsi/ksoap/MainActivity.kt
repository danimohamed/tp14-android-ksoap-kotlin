package ma.emsi.ksoap

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * TP14 : client SOAP Android en Kotlin.
 * Appelle le service SOAP Spring Boot (TP13) publie sur 10.0.2.2:8081/services/ws.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var status: TextView
    private lateinit var output: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        status = findViewById(R.id.status)
        output = findViewById(R.id.output)

        findViewById<Button>(R.id.btnLoad).setOnClickListener { callAllComptes() }
        findViewById<Button>(R.id.btnTotal).setOnClickListener { callSoldeTotal() }
    }

    private fun callAllComptes() = runCall("getAllComptes", ::renderComptes)

    private fun callSoldeTotal() = runCall("soldeTotal", ::renderSoldeTotal)

    private fun renderComptes(xml: String): String {
        val ids = Regex("<id>(\\d+)</id>").findAll(xml).map { it.groupValues[1] }.toList()
        val soldes = Regex("<solde>([\\d.]+)</solde>").findAll(xml).map { it.groupValues[1] }.toList()
        val types = Regex("<type>(\\w+)</type>").findAll(xml).map { it.groupValues[1] }.toList()
        return buildString {
            appendLine("Comptes recus via SOAP (${ids.size}) :")
            ids.indices.forEach { i ->
                appendLine(" #${ids[i]} - ${soldes.getOrElse(i) { "?" }} DH - ${types.getOrElse(i) { "?" }}")
            }
            appendLine()
            appendLine("Reponse SOAP (extrait) :")
            append(xml.take(300))
        }
    }

    private fun renderSoldeTotal(xml: String): String {
        val value = Regex("<return>([\\d.]+)</return>").find(xml)?.groupValues?.get(1) ?: "?"
        return "Solde total de la banque : $value DH\n\nReponse SOAP (extrait) :\n" + xml.take(260)
    }

    private fun runCall(operation: String, render: (String) -> String) {
        status.text = "Appel SOAP $operation en cours..."
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                try {
                    render(SoapClient.call(URL, NAMESPACE, operation))
                } catch (e: Exception) {
                    "Erreur SOAP : " + e.message
                }
            }
            status.text = "Service : $URL"
            output.text = result
        }
    }

    companion object {
        private const val NAMESPACE = "http://soap.emsi.ma/banque"
        private const val URL = "http://10.0.2.2:8081/services/ws"
    }
}
