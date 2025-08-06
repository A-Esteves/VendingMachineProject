object CoinAcceptor {
    val money = 0x20
    val moneyaccept = 0x10
    val store = 0x04
    val eject = 0x08

    fun init() {
        FileAccess.readTxt(COINS)
    }

    fun ejectCoins(i: Int): Int{
        TUI.writeCentered("Returned ${i/10.0} ", 1)
        TUI.drawEuroSign(1,14)
        HAL.setBits(eject)
        TUI.takesTime(1000)
        HAL.clrBits(eject)
        return i
    }

    fun hasCoin(): Boolean{
        return HAL.isBit(money)
    }

    fun acceptCoin() {
        HAL.setBits(moneyaccept)
        HAL.writeBits(moneyaccept, 0)
    }

    fun collectCoins(){
        HAL.clrBits(0xFB)
        HAL.setBits(store)
        TUI.takesTime(1000)
        HAL.clrBits(store)
    }

    fun payment(product : Product, array : ArrayList<Product>) {
        var i = 0
        var coins = 0
        var currprice = product.price
        while (true) {
            if (KBD.getKey() == '#') {
                LCD.clear()
                TUI.write("Vending Aborted", 0,1)
                if (i != 0) i = ejectCoins(i)
                TUI.takesTime(3000)
                return
            }
            while (hasCoin()) {
                coins += 50
                i += 5
                currprice -= 5
                acceptCoin()
                LCD.clear()
                TUI.writeCentered(product.name, 0)
                TUI.writeCentered("${currprice / 10.0} ", 1)
                TUI.drawEuroSign(1,9)
                while (hasCoin()){}
            }
            if (i == product.price) {
                CoinDeposit.depositCoins(product, array, coins)
                break
            }
        }
        Products.collectproduct(product)
    }
}

fun main(){
    HAL.clrBits(0xFB)
    HAL.setBits(0x04)
    HAL.clrBits(0x04)
}