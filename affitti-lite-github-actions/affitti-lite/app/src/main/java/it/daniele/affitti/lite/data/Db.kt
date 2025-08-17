package it.daniele.affitti.lite.data

import androidx.room.*
import kotlinx.datetime.LocalDate
import java.util.UUID

@Entity
data class Immobile(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val nome: String,
    val indirizzo: String? = null,
    val note: String? = null,
    val fotoPath: String? = null
)

@Entity
data class Inquilino(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val nome: String,
    val telefono: String? = null,
    val email: String? = null
)

@Entity(
    foreignKeys = [
        ForeignKey(entity = Immobile::class, parentColumns = ["id"], childColumns = ["immobileId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Inquilino::class, parentColumns = ["id"], childColumns = ["inquilinoId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("immobileId"), Index("inquilinoId")]
)
data class Contratto(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val immobileId: String,
    val inquilinoId: String,
    val inizio: LocalDate,
    val fine: LocalDate? = null,
    val canoneMensile: Long,
    val giornoScadenza: Int
)

@Entity(
    indices = [Index("contrattoId"), Index("stato"), Index("scadenza")]
)
data class Rata(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val contrattoId: String,
    val competenzaMese: Int,
    val competenzaAnno: Int,
    val scadenza: LocalDate,
    val importo: Long,
    val stato: String // DOVUTA, PARZIALE, PAGATA
)

@Entity(indices = [Index("rataId")])
data class Pagamento(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val rataId: String,
    val data: LocalDate,
    val importo: Long,
    val metodo: String? = null
)

@Dao
interface ImmobileDao {
    @Query("SELECT * FROM Immobile ORDER BY nome") suspend fun all(): List<Immobile>
    @Insert suspend fun insert(item: Immobile)
    @Delete suspend fun delete(item: Immobile)
}

@Dao
interface InquilinoDao {
    @Query("SELECT * FROM Inquilino ORDER BY nome") suspend fun all(): List<Inquilino>
    @Insert suspend fun insert(item: Inquilino)
    @Delete suspend fun delete(item: Inquilino)
}

@Dao
interface ContrattoDao {
    @Query("SELECT * FROM Contratto") suspend fun all(): List<Contratto>
    @Insert suspend fun insert(item: Contratto)
    @Delete suspend fun delete(item: Contratto)
}

@Dao
interface RataDao {
    @Query("SELECT * FROM Rata WHERE contrattoId = :contrattoId ORDER BY competenzaAnno, competenzaMese")
    suspend fun byContratto(contrattoId: String): List<Rata>

    @Query("SELECT * FROM Rata WHERE scadenza BETWEEN :from AND :to ORDER BY scadenza LIMIT 50")
    suspend fun prossime(from: LocalDate, to: LocalDate): List<Rata>

    @Insert suspend fun insertAll(items: List<Rata>)
    @Update suspend fun update(item: Rata)
}

@Dao
interface PagamentoDao {
    @Query("SELECT * FROM Pagamento WHERE rataId = :rataId")
    suspend fun byRata(rataId: String): List<Pagamento>

    @Insert suspend fun insert(item: Pagamento)
}

@Database(
    entities = [Immobile::class, Inquilino::class, Contratto::class, Rata::class, Pagamento::class],
    version = 2
)
@TypeConverters(Converters::class)
abstract class AppDb : RoomDatabase() {
    abstract fun immobileDao(): ImmobileDao
    abstract fun inquilinoDao(): InquilinoDao
    abstract fun contrattoDao(): ContrattoDao
    abstract fun rataDao(): RataDao
    abstract fun pagamentoDao(): PagamentoDao
}

class Converters {
    @TypeConverter
    fun fromLocalDate(d: LocalDate?): String? = d?.toString()
    @TypeConverter
    fun toLocalDate(s: String?): LocalDate? = s?.let { LocalDate.parse(it) }
}