// Custom exceptions used across the warehouse app

class ItemNotFoundException(message: String) : Exception(message)
class InvalidItemTypeException(message: String) : Exception(message)
class InvalidInputException(message: String) : Exception(message)
class ItemAlreadyExistsException(message: String) : Exception(message)

