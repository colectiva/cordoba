package com.colectiva.app.core

import android.content.Context
import android.view.View
import androidx.appcompat.app.AlertDialog
import com.google.android.material.snackbar.Snackbar
import com.colectiva.app.models.api.ApiFatalErrorResponse

data class ErrorWindowData(
    var icon: String = "\uE7BA",
    var iconColor: String = "#D98A00",
    var title: String = "Error",
    var subtitle: String = ""
)

object ErrorHandler {

    fun defaultHandler(): (ApiFatalErrorResponse) -> Unit {
        return { fatalError ->
            println("Error: ${fatalError.message}")
        }
    }

    fun alert(context: Context, alternativeTitle: String): (ApiFatalErrorResponse) -> Unit {
        return alert(context, ErrorWindowData().apply { title = alternativeTitle })
    }

    fun alert(context: Context, data: ErrorWindowData): (ApiFatalErrorResponse) -> Unit {
        return { fatalError ->
            val message = data.subtitle.ifEmpty { fatalError.message ?: "Ocurrió un error inesperado" }
            AlertDialog.Builder(context)
                .setTitle(data.title)
                .setMessage(message)
                .setPositiveButton("Aceptar") { dialog, _ -> dialog.dismiss() }
                .show()
        }
    }

    fun alert(context: Context, template: HttpErrorTemplate): (ApiFatalErrorResponse) -> Unit {
        return { fatalError ->
            val errorData = fatalError.status?.let { status ->
                template.with(fatalError).get(status)
            } ?: template.with(fatalError).getLocalError()

            alert(context, errorData)(fatalError)
        }
    }

    fun alert(context: Context): (ApiFatalErrorResponse) -> Unit {
        return alert(context, HttpErrorTemplate.default())
    }

    fun snackbar(view: View): (ApiFatalErrorResponse) -> Unit {
        return { fatalError ->
            Snackbar.make(
                view,
                fatalError.message ?: "Error inesperado",
                Snackbar.LENGTH_LONG
            ).show()
        }
    }
}