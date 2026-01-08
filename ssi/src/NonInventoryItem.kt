class NonInventoryItem(
    itemName: String,
    itemNumber: Int,
    itemDescription: String,
    private var location: String
) : Item(itemName, itemNumber, itemDescription) {

    fun getLocation(): String = location

    fun setLocation(newLocation: String) {
        location = newLocation
    }
}
