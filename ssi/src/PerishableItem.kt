import java.time.LocalDate

class PerishableItem(
    itemName: String,
    itemNumber: Int,
    itemDescription: String,
    quantity: Int,
    location: String,
    private var expirationDate: LocalDate
) : InventoryItem(itemName, itemNumber, itemDescription, quantity, location) {

    fun getExpirationDate(): LocalDate = expirationDate

    fun setExpirationDate(newExpirationDate: LocalDate) {
        expirationDate = newExpirationDate
    }

    fun isExpired(): Boolean = LocalDate.now().isAfter(expirationDate)

    fun daysUntilExpiration(): Long {
        val today = LocalDate.now()
        return java.time.temporal.ChronoUnit.DAYS.between(today, expirationDate)
    }
}
