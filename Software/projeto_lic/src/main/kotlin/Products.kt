data class Product(val number: Int, val name: String, var quantity: Int, var price: Int)
object Products {

    fun splitArray(array: ArrayList<String>): ArrayList<String> {
        val newArray = ArrayList<String>()
        array.forEach { newArray += it.split(";") }
        return newArray
    }

    fun fileToProductsList(): ArrayList<Product> {
        val array = splitArray(FileAccess.readTxt(FileAccess.PRODUCTS))
        val productsArray = arrayListOf<Product>()
        for (i in 0 until array.size step 4) {
            productsArray += Product(array[i].toInt(), array[i+1], array[i+2].toInt(), array[i+3].toInt())

        }
        return productsArray
    }

    fun getProduct(n:Int,array:ArrayList<Product>):Product? {
        val array = array.filter{it.number==n}
        return if (array.isNotEmpty()) array.first() else null
    }

    fun getProductIdx(pNumber: Int,array:ArrayList<Product>): Int {
        for (i in 0 until array.size)
            if (array[i].number == pNumber) return i
        return -1
    }

    fun editQuantity(pNumber : Int, quantity : Int, array : ArrayList<Product>): ArrayList<Product> {
        for (i in 0 until array.size) {
            if (array[i].number == pNumber) {
                array[i].quantity = quantity
            }
        }
        return array
    }

    fun removeProduct(pNumber : Int, array : ArrayList<Product>): ArrayList<Product>{
        for (i in 0 until array.size - 1) {
            if (array[i].number == pNumber) {
                array -= array[i]
            }
        }
        return array
    }

    fun collectproduct(product : Product) {
        LCD.clear()
        TUI.writeCentered(product.name, 0)
        TUI.write("Collect Product", 1,0)
        TUI.takesTime(1000)
        Dispenser.dispense(product.number)
        LCD.clear()
        TUI.writeCentered("Thank You", 0)
        TUI.writeCentered("See You Again", 1)
        TUI.takesTime(2000)
    }
}

fun main(){

}
