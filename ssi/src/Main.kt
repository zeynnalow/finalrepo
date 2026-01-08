import java.time.LocalDate

fun main() {
    val warehouse = WarehouseManager()
    var running = true



    while (running) {
        println("\n--- MAIN MENU ---")
        println("1. Add Inventory Item")
        println("2. Add Non-Inventory Item")
        println("3. Add Perishable Item")
        println("4. Add Non-Perishable Item")
        println("5. Remove Item")
        println("6. Update Item Quantity")
        println("7. Update Item Location")
        println("8. List All Items")
        println("9. Search Item by Number")
        println("10. Search Items by Name")
        println("11. Search Items by Location")
        println("12. Exit")
        print("\nEnter your choice: ")

        when (readlnOrNull()?.toIntOrNull()) {
            1 -> addInventoryItem(warehouse)
            2 -> addNonInventoryItem(warehouse)
            3 -> addPerishableItem(warehouse)
            4 -> addNonPerishableItem(warehouse)
            5 -> removeItem(warehouse)
            6 -> updateQuantity(warehouse)
            7 -> updateLocation(warehouse)
            8 -> warehouse.listAllItems()
            9 -> searchItem(warehouse)
            10 -> searchByName(warehouse)
            11 -> searchByLocation(warehouse)
            12 -> {
                println("\nThank you for using Warehouse Counter App!")
                running = false
            }
            else -> println("\nInvalid choice! Please try again.")
        }
    }
}

fun promptUniqueItemNumber(warehouse: WarehouseManager): Int? {
    while (true) {
        print("Enter item number (or press Enter to cancel): ")
        val input = readlnOrNull()?.trim()
        if (input.isNullOrEmpty()) return null
        val num = input.toIntOrNull()
        if (num == null || num <= 0) {
            println("Invalid input: item number must be a positive integer.")
            continue
        }
        if (warehouse.hasItem(num)) {
            println("Item number #$num already exists. Please enter a different number or press Enter to cancel.")
            continue
        }
        return num
    }
}

// New: prompt for a unique item name (case-insensitive). Blank cancels.
fun promptUniqueItemName(warehouse: WarehouseManager): String? {
    while (true) {
        print("Enter item name (or press Enter to cancel): ")
        val input = readlnOrNull()?.trim()
        if (input.isNullOrEmpty()) return null
        if (warehouse.hasItemWithName(input)) {
            println("An item named '$input' already exists. Please enter a different name or press Enter to cancel.")
            continue
        }
        return input
    }
}

// New: prompt for a unique location. Blank cancels.
fun promptUniqueLocation(warehouse: WarehouseManager): String? {
    while (true) {
        print("Enter location (or press Enter to cancel): ")
        val input = readlnOrNull()?.trim()
        if (input.isNullOrEmpty()) return null
        if (warehouse.hasItemWithLocation(input)) {
            println("That location ('$input') is already assigned to another item. Please enter a different location or press Enter to cancel.")
            continue
        }
        return input
    }
}

fun addInventoryItem(warehouse: WarehouseManager) {
    println("\n--- Add Inventory Item ---")

    val name = promptUniqueItemName(warehouse) ?: run {
        println("Item addition canceled — returning to the main menu.")
        return
    }

    val number = promptUniqueItemNumber(warehouse) ?: run {
        println("Item addition canceled — returning to the main menu.")
        return
    }

    print("Enter item description: ")
    val description = readlnOrNull()?.trim() ?: ""
    if (description.isEmpty()) {
        println("Error: Item description cannot be empty. Operation canceled.")
        return
    }

    print("Enter quantity: ")
    val quantity = InventoryItem.parseQuantity(readlnOrNull())
    if (quantity == null) {
        println("Invalid quantity: please enter an integer >= ${InventoryItem.MIN_QUANTITY}. Operation canceled.")
        return
    }

    val locationStr = promptUniqueLocation(warehouse) ?: run {
        println("Item addition canceled — returning to the main menu.")
        return
    }
    val locationObj = Location(locationStr)

    val item = InventoryItem(name, number, description, quantity, locationObj.toString())
    try {
        warehouse.addItem(item)
    } catch (e: ItemAlreadyExistsException) {
        println("Error: ${e.message}")
    } catch (e: Exception) {
        println("Error: ${e.message}")
    }
}

fun addNonInventoryItem(warehouse: WarehouseManager) {
    println("\n--- Add Non-Inventory Item ---")

    val name = promptUniqueItemName(warehouse) ?: run {
        println("Item addition canceled — returning to the main menu.")
        return
    }

    val number = promptUniqueItemNumber(warehouse) ?: run {
        println("Item addition canceled — returning to the main menu.")
        return
    }

    print("Enter item description: ")
    val description = readlnOrNull()?.trim() ?: ""
    if (description.isEmpty()) {
        println("Error: Item description cannot be empty. Operation canceled.")
        return
    }

    val locationStr = promptUniqueLocation(warehouse) ?: run {
        println("Item addition canceled — returning to the main menu.")
        return
    }
    val locationObj = Location(locationStr)

    val item = NonInventoryItem(name, number, description, locationObj.toString())
    try {
        warehouse.addItem(item)
    } catch (e: ItemAlreadyExistsException) {
        println("Error: ${e.message}")
    } catch (e: Exception) {
        println("Error: ${e.message}")
    }
}

fun addPerishableItem(warehouse: WarehouseManager) {
    println("\n--- Add Perishable Item ---")

    val name = promptUniqueItemName(warehouse) ?: run {
        println("Item addition canceled — returning to the main menu.")
        return
    }

    val number = promptUniqueItemNumber(warehouse) ?: run {
        println("Item addition canceled — returning to the main menu.")
        return
    }

    print("Enter item description: ")
    val description = readlnOrNull()?.trim() ?: ""
    if (description.isEmpty()) {
        println("Error: Item description cannot be empty. Operation canceled.")
        return
    }

    print("Enter quantity: ")
    val quantity = InventoryItem.parseQuantity(readlnOrNull())
    if (quantity == null) {
        println("Invalid quantity: please enter an integer >= ${InventoryItem.MIN_QUANTITY}. Operation canceled.")
        return
    }

    val locationStr = promptUniqueLocation(warehouse) ?: run {
        println("Item addition canceled — returning to the main menu.")
        return
    }
    val locationObj = Location(locationStr)

    print("Enter expiration date (YYYY-MM-DD): ")
    val dateInput = readlnOrNull()?.trim() ?: ""
    val expirationDate = try {
        LocalDate.parse(dateInput)
    } catch (e: Exception) {
        println("Invalid date format — expected YYYY-MM-DD. Item addition canceled.")
        return
    }

    val item = PerishableItem(name, number, description, quantity, locationObj.toString(), expirationDate)
    try {
        warehouse.addItem(item)
    } catch (e: ItemAlreadyExistsException) {
        println("Error: ${e.message}")
    } catch (e: Exception) {
        println("Error: ${e.message}")
    }
}

fun addNonPerishableItem(warehouse: WarehouseManager) {
    println("\n--- Add Non-Perishable Item ---")

    val name = promptUniqueItemName(warehouse) ?: run {
        println("Item addition canceled — returning to the main menu.")
        return
    }

    val number = promptUniqueItemNumber(warehouse) ?: run {
        println("Item addition canceled — returning to the main menu.")
        return
    }

    print("Enter item description: ")
    val description = readlnOrNull()?.trim() ?: ""
    if (description.isEmpty()) {
        println("Error: Item description cannot be empty. Operation canceled.")
        return
    }

    print("Enter quantity: ")
    val quantity = InventoryItem.parseQuantity(readlnOrNull())
    if (quantity == null) {
        println("Invalid quantity: please enter an integer >= ${InventoryItem.MIN_QUANTITY}. Operation canceled.")
        return
    }

    val locationStr = promptUniqueLocation(warehouse) ?: run {
        println("Item addition canceled — returning to the main menu.")
        return
    }
    val locationObj = Location(locationStr)

    print("Enter shelf life (e.g., 'Indefinite', '2 years'): ")
    val shelfLife = readlnOrNull()?.trim()
    if (shelfLife.isNullOrEmpty()) {
        println("Error: Shelf life cannot be empty. Operation canceled.")
        return
    }

    val item = NonPerishableItem(name, number, description, quantity, locationObj.toString(), shelfLife)
    try {
        warehouse.addItem(item)
    } catch (e: ItemAlreadyExistsException) {
        println("Error: ${e.message}")
    } catch (e: Exception) {
        println("Error: ${e.message}")
    }
}

fun removeItem(warehouse: WarehouseManager) {
    println("\n--- Remove Item ---")
    print("Enter item number to remove: ")
    val number = readlnOrNull()?.toIntOrNull()
    if (number == null || number <= 0) {
        println("Invalid input: item number must be a positive integer.")
        return
    }
    try {
        warehouse.removeItem(number)
    } catch (e: ItemNotFoundException) {
        println("Error: ${e.message}")
    }
}

fun updateQuantity(warehouse: WarehouseManager) {
    println("\n--- Update Item Quantity ---")

    print("Enter item number: ")
    val number = readlnOrNull()?.toIntOrNull()
    if (number == null || number <= 0) {
        println("Invalid input: item number must be a positive integer.")
        return
    }

    // Prevent attempts to update quantity on non-inventory items
    if (!warehouse.isInventoryItem(number)) {
        println("Cannot update quantity: Item #$number is not an inventory item.")
        return
    }

    print("Enter new quantity: ")
    val quantity = InventoryItem.parseQuantity(readlnOrNull())
    if (quantity == null) {
        println("Invalid quantity: please enter an integer >= ${InventoryItem.MIN_QUANTITY}.")
        return
    }

    try {
        warehouse.updateQuantity(number, quantity)
    } catch (e: ItemNotFoundException) {
        println("Error: ${e.message}")
    }
}

fun updateLocation(warehouse: WarehouseManager) {
    println("\n--- Update Item Location ---")
    print("Enter item number: ")
    val number = readlnOrNull()?.toIntOrNull()
    if (number == null || number <= 0) {
        println("Invalid input: item number must be a positive integer.")
        return
    }

    while (true) {
        print("Enter new location (or press Enter to cancel): ")
        val newLocationStr = readlnOrNull()?.trim()
        if (newLocationStr.isNullOrEmpty()) {
            println("Location update canceled — returning to the main menu.")
            return
        }

        if (warehouse.isLocationUsedByOther(newLocationStr, number)) {
            println("That location ('$newLocationStr') is already assigned to another item — enter a different location or press Enter to cancel.")
            continue
        }

        val newLocationObj = Location(newLocationStr)
        try {
            warehouse.updateLocation(number, newLocationObj.toString())
            return
        } catch (e: ItemNotFoundException) {
            println("Error: ${e.message}")
            return
        }
    }
}

fun searchItem(warehouse: WarehouseManager) {
    println("\n--- Search Item by Number ---")
    print("Enter item number: ")
    val number = readlnOrNull()?.toIntOrNull()
    if (number == null || number <= 0) {
        println("Error: Item number must be a positive integer!")
        return
    }

    warehouse.searchItem(number)
}

fun searchByName(warehouse: WarehouseManager) {
    println("\n--- Search Items by Name ---")
    print("Enter search term: ")
    val searchTerm = readlnOrNull()?.trim()
    if (searchTerm.isNullOrEmpty()) {
        println("Error: Search term cannot be empty!")
        return
    }

    warehouse.searchByName(searchTerm)
}

fun searchByLocation(warehouse: WarehouseManager) {
    println("\n--- Search Items by Location ---")
    print("Enter location: ")
    val locationStr = readlnOrNull()?.trim()
    if (locationStr.isNullOrEmpty()) {
        println("Error: Location cannot be empty!")
        return
    }
    val locationObj = Location(locationStr)

    warehouse.searchByLocation(locationObj.toString())
}
