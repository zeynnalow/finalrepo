data class Location(val text: String) {
    fun brief(): String = text.trim()

    override fun toString(): String = text
}

