package it.daniele.affitti.lite.data

import android.content.Context
import androidx.room.Room
import kotlinx.datetime.*
import kotlin.math.min

class Repository private constructor(context: Context) {
    private val db = Room.databaseBuilder(context, AppDb::class.java, "affitti.db")
        .fallbackToDestructiveMigration()
        .build()

    companion object {
        @Volatile private var INSTANCE: Repository? = null
        fun get(context: Context): Repository = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Repository(context.applicationContext).also { INSTANCE = it }
        }
    }

    suspend fun listImmobili() = db.immobileDao().all()
    suspend fun listInquilini() = db.inquilinoDao().all()

    suspend fun addImmobile(nome: String, indirizzo: String?, note: String?, fotoPath: String?) {
        db.immobileDao().insert(Immobile(nome = nome, indirizzo = indirizzo, note = note, fotoPath = fotoPath))
    }

    suspend fun addInquilino(nome: String, telefono: String?, email: String?) {
        db.inquilinoDao().insert(Inquilino(nome = nome, telefono = telefono, email = email))
    }

    suspend fun listProssimeRate(): List<Rata> {
        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
        val to = today.plus(DatePeriod(months = 1))
        return db.rataDao().prossime(today, to)
    }

    suspend fun creaContratto(immobile: Immobile, inquilino: Inquilino, inizio: LocalDate, fine: LocalDate?, canoneMensileCents: Long, giornoScadenza: Int) {
        val contr = Contratto(
            immobileId = immobile.id,
            inquilinoId = inquilino.id,
            inizio = inizio,
            fine = fine,
            canoneMensile = canoneMensileCents,
            giornoScadenza = giornoScadenza
        )
        db.contrattoDao().insert(contr)
        val rate = generaRate(contr)
        db.rataDao().insertAll(rate)
    }

    private fun generaRate(c: Contratto): List<Rata> {
        val startYm = YearMonth(c.inizio.year, c.inizio.monthNumber)
        val endCandidate = startYm.plus(DatePeriod(months = 11))
        val endYm = c.fine?.let { end ->
            val ym = YearMonth(end.year, end.monthNumber)
            if (ym < endCandidate) ym else endCandidate
        } ?: endCandidate

        val months = mutableListOf<YearMonth>()
        var ym = startYm
        while (ym <= endYm) {
            months.add(ym)
            ym = ym.plus(DatePeriod(months = 1))
        }

        return months.map { ym0 ->
            val lastDay = YearMonth(ym0.year, ym0.monthNumber).atEndOfMonth().dayOfMonth
            val day = min(c.giornoScadenza, lastDay)
            val scadenza = LocalDate(ym0.year, ym0.monthNumber, day)
            Rata(
                contrattoId = c.id,
                competenzaMese = ym0.monthNumber,
                competenzaAnno = ym0.year,
                scadenza = scadenza,
                importo = c.canoneMensile,
                stato = "DOVUTA"
            )
        }
    }
}