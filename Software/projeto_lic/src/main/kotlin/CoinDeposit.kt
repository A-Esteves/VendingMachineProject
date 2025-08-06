object CoinDeposit {
    val productsFile = "PRODUCTS.txt"
    val coinsFile = "CoinDeposit.txt"

    fun depositCoins(product : Product, array : ArrayList<Product>, coins: Int){
        CoinAcceptor.collectCoins()
        FileAccess.writeTxt(productsFile, Products.editQuantity(product.number, product.quantity - 1, array))
        FileAccess.writeTxtCoins(coinsFile, 1, coins)
    }

}

fun main() {

}