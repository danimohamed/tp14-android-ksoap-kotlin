package ma.emsi.ksoap

import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * Petit client SOAP ecrit sans dependance externe (alternative a KSOAP2 quand
 * l'artefact Maven n'est pas resolvable hors ligne). Il construit l'enveloppe
 * SOAP 1.1 et poste le message sur l'endpoint, exactement comme le ferait
 * SoapSerializationEnvelope + HttpTransportSE.
 */
object SoapClient {

    fun call(endpoint: String, namespace: String, operation: String, params: Map<String, String> = emptyMap()): String {
        val body = buildString {
            append("<ns:$operation>")
            params.forEach { (k, v) -> append("<$k>").append(v).append("</$k>") }
            append("</ns:$operation>")
        }
        val envelope = """<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ns="$namespace">
  <soapenv:Body>$body</soapenv:Body>
</soapenv:Envelope>"""

        val connection = URL(endpoint).openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.setRequestProperty("Content-Type", "text/xml; charset=UTF-8")
            connection.setRequestProperty("SOAPAction", "")
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { it.write(envelope) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val payload = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            if (code in 200..299) payload else "HTTP $code : $payload"
        } finally {
            connection.disconnect()
        }
    }
}
