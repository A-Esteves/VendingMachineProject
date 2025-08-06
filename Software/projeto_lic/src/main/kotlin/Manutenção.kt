import Products.fileToProductsList
import Products.getProduct
import TUI.DIGIT
import TUI.takesTime
import isel.leic.utils.Time
import kotlin.system.exitProcess

object Manutencao {
    const val MANUTENCAO = 0x80
    var ARRAY = fileToProductsList()

    fun removal(array : ArrayList<Product>){
        TUI.writeFirstProduct(array)
        val number = App.runProgram(array)
        TUI.clear()
        val product = getProduct(number, array)
        TUI.writeCentered("Remover ${product?.name}?", 0)
        TUI.writeCentered("Yes->1 No->Other", 1)
        var res = KBD.getKey()
        while(res == KBD.NONE.toChar()) res = KBD.getKey()
        if(res == '1'){
            Products.removeProduct(number, array)
            TUI.clear()
            TUI.writeCentered("${product?.name} removido.", 0)
            maintenance(array)
        }
        else
            maintenance(array)
    }

    fun shutdown(array : ArrayList<Product>){
        TUI.write("Desligar?", 0, 0)
        TUI.write("1->Y Outro->N", 1, 0)
        val number = TUI.read_number_2(1)
        if(number != 1) App.startProgram(array)
        else {
            TUI.clear()
            FileAccess.writeTxt("PRODUCTS.txt", array)
            exitProcess(-1)
        }
    }

    fun update(array : ArrayList<Product>){
        TUI.writeFirstProduct(array)
        val number = App.runProgram(array)
        if (number!in array.map{it.number}) return
        val finalQuantity = checkQuantity(number,array)
        if (finalQuantity==-1) return
        TUI.clear()
        TUI.writeCentered("$finalQuantity",0)
        TUI.writeCentered("Yes->1 No->Other", 1)
        var res = KBD.getKey()
        while(res == KBD.NONE.toChar()) res = KBD.getKey()
        if (res == '1') Products.editQuantity(number, finalQuantity, array)
        else maintenance(array)
    }

//produto a null quando tem 0 de quantidade no update
    fun checkQuantity (number :Int , array: ArrayList<Product>) :Int{
        DIGIT=-1
        TUI.clear()
        val product = getProduct(number, array)
        var pastN = 0
        var quantityFirstN= -1
        var quantity = -1

        TUI.writeCentered("${product?.name}", 0)
        TUI.writeCentered("Quantidade:??", 1)
        while(quantityFirstN<0) {
            quantityFirstN = TUI.read_number_TUI(array)
            if (pastN==-1&&quantityFirstN==-1) return -1
            pastN=quantityFirstN
        }
        TUI.writeCentered("Quantidade:$quantityFirstN?", 1)

        while(quantity<0) {
            quantity = TUI.read_number_TUI(array)


            if (pastN==-1&&quantity==-1) return -1
            pastN=quantity
        }
        if (quantity<10) quantity += quantityFirstN * 10

        return if (quantity <= 20) quantity else checkQuantity(number,array)
    }

    fun dispense(array : ArrayList<Product>){
        TUI.writeFirstProduct(array)
        var number = App.runProgram(array)
        if (number==-1) App.startProgram(array)
        LCD.clear()
        var product = getProduct(number,array)
        if (product!= null){
        TUI.writeCentered(product.name, 0)
        TUI.writeCentered("* to print", 1)
        while(KBD.getKey() != '*'){}
        LCD.clear()
        TUI.write(product.name, 0, 0)
        TUI.writeCentered("collect product", 1)
        Dispenser.dispense(product.number)
        App.startProgram(array)
        }
        else dispense(array)
    }

    fun maintenance(array : ArrayList<Product>){
        while (HAL.isBit(MANUTENCAO)) {

            TUI.clear()
            var res = '0'
            val arr = arrayOf("1->Dispense Test", "2->Update Prod", "3->Remove Prod", "4->Shutdown")
            var i = 0
            while (KBD.getKey() != '1' || KBD.getKey() != '2' || KBD.getKey() != '3' || KBD.getKey() != '4') {
                if (!HAL.isBit(MANUTENCAO)) {
                    App.startProgram(array)
                    return}
                TUI.clear()
                TUI.write("Maintenance Mode", 0, 0)
                TUI.write(arr[i], 1, 0)
                Time.sleep(1000)
                i++
                if (i == 4) i = 0
                res = KBD.getKey()
                if (res == '1' || res == '2' || res == '3' || res == '4') break
            }
            TUI.clear()
            when (res) {
                '1' -> dispense(array)
                '2' -> update(array)
                '3' -> removal(array)
                '4' -> shutdown(array)
            }
            FileAccess.writeTxt("PRODUCTS.txt", array)
        }
    }
}

fun main() {
    TUI.init()
    Manutencao.maintenance(Manutencao.ARRAY)
}