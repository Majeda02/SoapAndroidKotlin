package ma.projet.soapclient.ws

import ma.projet.soapclient.beans.Compte
import ma.projet.soapclient.beans.TypeCompte
import org.ksoap2.SoapEnvelope
import org.ksoap2.serialization.SoapObject
import org.ksoap2.serialization.SoapSerializationEnvelope
import org.ksoap2.transport.HttpTransportSE
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class Service {
    private val NAMESPACE = "http://ws.soapAcount/"
    private val URL = "http://10.0.2.2:8082/services/ws"
    private val METHOD_GET_COMPTES = "getComptes"
    private val METHOD_CREATE_COMPTE = "createCompte"
    private val METHOD_DELETE_COMPTE = "deleteCompte"

    private fun envelope(request: SoapObject): SoapSerializationEnvelope {
        return SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
            dotNet = false
            setOutputSoapObject(request)
        }
    }

    fun getComptes(): List<Compte> {
        val request = SoapObject(NAMESPACE, METHOD_GET_COMPTES)
        val env = envelope(request)
        val transport = HttpTransportSE(URL)

        val comptes = mutableListOf<Compte>()
        try {
            // If your server requires SOAPAction, replace "" with "$NAMESPACE$METHOD_GET_COMPTES"
            transport.call("", env)

            val response = env.bodyIn as? SoapObject ?: return emptyList()

            for (i in 0 until response.propertyCount) {
                val soapCompte = response.getProperty(i) as SoapObject

                val id = soapCompte.getPropertySafelyAsString("id")?.toLongOrNull()
                val solde = soapCompte.getPropertySafelyAsString("solde")?.toDoubleOrNull() ?: 0.0

                val dateStr = soapCompte.getPropertySafelyAsString("dateCreation") ?: ""
                val date = try {
                    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateStr) ?: Date()
                } catch (_: Exception) {
                    Date()
                }

                val typeStr = soapCompte.getPropertySafelyAsString("type") ?: "COURANT"
                val type = try {
                    TypeCompte.valueOf(typeStr)
                } catch (_: Exception) {
                    TypeCompte.COURANT
                }

                comptes.add(Compte(id, solde, date, type))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return comptes
    }

    fun createCompte(solde: Double, type: TypeCompte): Boolean {
        val request = SoapObject(NAMESPACE, METHOD_CREATE_COMPTE).apply {
            addProperty("solde", solde)
            addProperty("type", type.name)
        }
        val env = envelope(request)
        val transport = HttpTransportSE(URL)

        return try {
            transport.call("", env)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun deleteCompte(id: Long): Boolean {
        val request = SoapObject(NAMESPACE, METHOD_DELETE_COMPTE).apply {
            addProperty("id", id)
        }
        val env = envelope(request)
        val transport = HttpTransportSE(URL)

        return try {
            transport.call("", env)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
