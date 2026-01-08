open class InventoryItem(
    itemName: String,
    itemNumber: Int,
    itemDescription: String,
    private var quantity: Int,
    private var location: String
) : Item(itemName, itemNumber, itemDescription) {


    fun getQuantity(): Int = quantity
    fun getLocation(): String = location

    fun setQuantity(newQuantity: Int) {
        if (newQuantity >= 0) {
            quantity = newQuantity
        }
    }

    fun setLocation(newLocation: String) {
        location = newLocation
    }

    companion object {
        const val MIN_QUANTITY = 0

        fun parseQuantity(input: String?): Int? {
            val value = input?.trim()?.toIntOrNull() ?: return null
            return if (value >= MIN_QUANTITY) value else null
        }
    }
}