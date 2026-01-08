abstract class Item(
    private val itemName: String,
    private val itemNumber: Int,
    private val itemDescription: String
) {
    fun getItemName(): String = itemName
    fun getItemNumber(): Int = itemNumber
    fun getItemDescription(): String = itemDescription
}

