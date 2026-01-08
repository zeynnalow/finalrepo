class WarehouseManager : Warehouse {
    // Use a map keyed by item number to guarantee uniqueness and O(1) lookups
    private val items = mutableMapOf<Int, Item>()

    // Helper to check if an item number already exists
    fun hasItem(itemNumber: Int): Boolean = items.containsKey(itemNumber)

    // New helper: whether the item with given number is an InventoryItem
    fun isInventoryItem(itemNumber: Int): Boolean {
        val item = items[itemNumber] ?: return false
        return item is InventoryItem
    }

    // New helper: get the ItemType enum for a stored item
    fun getItemType(itemNumber: Int): ItemType? {
        val item = items[itemNumber] ?: return null
        return when (item) {
            is PerishableItem -> ItemType.PERISHABLE
            is NonPerishableItem -> ItemType.NON_PERISHABLE
            is InventoryItem -> ItemType.INVENTORY
            is NonInventoryItem -> ItemType.NON_INVENTORY
            else -> null
        }
    }

    // New helpers: check uniqueness by name and by location
    fun hasItemWithName(name: String): Boolean = items.values.any { it.getItemName().equals(name, ignoreCase = true) }

    fun hasItemWithLocation(location: String): Boolean = items.values.any { item ->
        when (item) {
            is InventoryItem -> item.getLocation().equals(location, ignoreCase = true)
            is NonInventoryItem -> item.getLocation().equals(location, ignoreCase = true)
            else -> false
        }
    }

    /**
     * Check whether a location is used by another item (not the given itemNumber).
     */
    fun isLocationUsedByOther(location: String, itemNumber: Int): Boolean {
        return items.values.any { item ->
            val sameLocation = when (item) {
                is InventoryItem -> item.getLocation().equals(location, ignoreCase = true)
                is NonInventoryItem -> item.getLocation().equals(location, ignoreCase = true)
                else -> false
            }
            sameLocation && item.getItemNumber() != itemNumber
        }
    }

    override fun addItem(item: Item) {
        val key = item.getItemNumber()
        if (items.containsKey(key)) {
            println("[DEBUG] Duplicate item detected in WarehouseManager for item #$key")
            throw ItemAlreadyExistsException("Item #$key already exists")
        }

        // Enforce unique name
        val name = item.getItemName()
        if (hasItemWithName(name)) {
            println("[DEBUG] Duplicate name detected in WarehouseManager for name '$name'")
            throw ItemAlreadyExistsException("Item with name '$name' already exists")
        }

        // Enforce unique location for items that have a location
        val location = when (item) {
            is InventoryItem -> item.getLocation()
            is NonInventoryItem -> item.getLocation()
            else -> null
        }
        if (location != null && hasItemWithLocation(location)) {
            println("[DEBUG] Duplicate location detected in WarehouseManager for location '$location'")
            throw ItemAlreadyExistsException("Item with location '$location' already exists")
        }

        items[key] = item
        println("Added: ${item.getItemName()} (Item #${item.getItemNumber()})")
    }

    override fun removeItem(itemNumber: Int) {
        val item = items.remove(itemNumber)
        if (item != null) {
            println("Removed: ${item.getItemName()} (Item #$itemNumber)")
        } else {
            throw ItemNotFoundException("Item #$itemNumber not found")
        }
    }

    override fun updateQuantity(itemNumber: Int, newQuantity: Int) {
        val item = items[itemNumber]
        if (item == null) {
            throw ItemNotFoundException("Item #$itemNumber not found")
        }
        if (item is InventoryItem) {
            item.setQuantity(newQuantity)
            println("Updated Item #$itemNumber quantity to $newQuantity")
        } else {
            throw InvalidItemTypeException("Item #$itemNumber is not an inventory item")
        }
    }

    fun updateLocation(itemNumber: Int, newLocation: String) {
        val item = items[itemNumber]
        when (item) {
            is InventoryItem -> {
                item.setLocation(newLocation)
                println("Location updated successfully for ${item.getItemName()}!")
            }
            is NonInventoryItem -> {
                item.setLocation(newLocation)
                println("Location updated successfully for ${item.getItemName()}!")
            }
            null -> throw ItemNotFoundException("Item #$itemNumber not found")
            else -> throw InvalidItemTypeException("Item #$itemNumber has an unsupported type for location update")
        }
    }

    fun listAllItems() {
        println("\n=== Warehouse Inventory ===")
        if (items.isEmpty()) {
            println("No items in warehouse")
            return
        }
        items.values.forEach { item ->
            when (item) {
                is PerishableItem -> {
                    val status = if (item.isExpired()) " [EXPIRED]" else " [Expires in ${item.daysUntilExpiration()} days]"
                    println("${item.getItemName()} (#${item.getItemNumber()}) - Qty: ${item.getQuantity()}, Location: ${item.getLocation()}$status [Perishable]")
                }
                is NonPerishableItem -> println("${item.getItemName()} (#${item.getItemNumber()}) - Qty: ${item.getQuantity()}, Location: ${item.getLocation()}, Shelf Life: ${item.getShelfLife()} [Non-Perishable]")
                is InventoryItem -> println("${item.getItemName()} (#${item.getItemNumber()}) - Qty: ${item.getQuantity()}, Location: ${item.getLocation()}")
                is NonInventoryItem -> println("${item.getItemName()} (#${item.getItemNumber()}) - Location: ${item.getLocation()} [Non-Inventory]")
            }
        }
    }

    fun searchItem(itemNumber: Int) {
        val item = items[itemNumber]
        if (item != null) {
            println("\n--- Item Found ---")
            println("Name: ${item.getItemName()}")
            println("Number: ${item.getItemNumber()}")
            println("Description: ${item.getItemDescription()}")
            when (item) {
                is PerishableItem -> {
                    println("Type: Perishable Item")
                    println("Quantity: ${item.getQuantity()}")
                    println("Location: ${item.getLocation()}")
                    println("Expiration Date: ${item.getExpirationDate()}")
                    println("Status: ${if (item.isExpired()) "EXPIRED" else "Valid (${item.daysUntilExpiration()} days remaining)"}")
                }
                is NonPerishableItem -> {
                    println("Type: Non-Perishable Item")
                    println("Quantity: ${item.getQuantity()}")
                    println("Location: ${item.getLocation()}")
                    println("Shelf Life: ${item.getShelfLife()}")
                }
                is InventoryItem -> {
                    println("Type: Inventory Item")
                    println("Quantity: ${item.getQuantity()}")
                    println("Location: ${item.getLocation()}")
                }
                is NonInventoryItem -> {
                    println("Type: Non-Inventory Item")
                    println("Location: ${item.getLocation()}")
                }
            }
        } else {
            println("Item #$itemNumber not found in warehouse")
        }
    }

    fun searchByName(searchTerm: String) {
        println("\n=== Search Results for Name: '$searchTerm' ===")
        val results = items.values.filter { it.getItemName().contains(searchTerm, ignoreCase = true) }

        if (results.isEmpty()) {
            println("No items found matching '$searchTerm'")
            return
        }

        println("Found ${results.size} item(s):")
        results.forEach { item ->
            println("\n--- Item ---")
            println("Name: ${item.getItemName()}")
            println("Number: ${item.getItemNumber()}")
            println("Description: ${item.getItemDescription()}")
            when (item) {
                is PerishableItem -> {
                    println("Type: Perishable Item")
                    println("Quantity: ${item.getQuantity()}")
                    println("Location: ${item.getLocation()}")
                    println("Expiration Date: ${item.getExpirationDate()}")
                    println("Status: ${if (item.isExpired()) "EXPIRED" else "Valid (${item.daysUntilExpiration()} days remaining)"}")
                }
                is NonPerishableItem -> {
                    println("Type: Non-Perishable Item")
                    println("Quantity: ${item.getQuantity()}")
                    println("Location: ${item.getLocation()}")
                    println("Shelf Life: ${item.getShelfLife()}")
                }
                is InventoryItem -> {
                    println("Type: Inventory Item")
                    println("Quantity: ${item.getQuantity()}")
                    println("Location: ${item.getLocation()}")
                }
                is NonInventoryItem -> {
                    println("Type: Non-Inventory Item")
                    println("Location: ${item.getLocation()}")
                }
            }
        }
    }

    fun searchByLocation(location: String) {
        println("\n=== Search Results for Location: '$location' ===")
        val results = items.values.filter { item ->
            when (item) {
                is InventoryItem -> item.getLocation().contains(location, ignoreCase = true)
                is NonInventoryItem -> item.getLocation().contains(location, ignoreCase = true)
                else -> false
            }
        }

        if (results.isEmpty()) {
            println("No items found in location '$location'")
            return
        }

        println("Found ${results.size} item(s):")
        results.forEach { item ->
            println("\n--- Item ---")
            println("Name: ${item.getItemName()}")
            println("Number: ${item.getItemNumber()}")
            println("Description: ${item.getItemDescription()}")
            when (item) {
                is PerishableItem -> {
                    println("Type: Perishable Item")
                    println("Quantity: ${item.getQuantity()}")
                    println("Location: ${item.getLocation()}")
                    println("Expiration Date: ${item.getExpirationDate()}")
                    println("Status: ${if (item.isExpired()) "EXPIRED" else "Valid (${item.daysUntilExpiration()} days remaining)"}")
                }
                is NonPerishableItem -> {
                    println("Type: Non-Perishable Item")
                    println("Quantity: ${item.getQuantity()}")
                    println("Location: ${item.getLocation()}")
                    println("Shelf Life: ${item.getShelfLife()}")
                }
                is InventoryItem -> {
                    println("Type: Inventory Item")
                    println("Quantity: ${item.getQuantity()}")
                    println("Location: ${item.getLocation()}")
                }
                is NonInventoryItem -> {
                    println("Type: Non-Inventory Item")
                    println("Location: ${item.getLocation()}")
                }
            }
        }
    }

}
