import java.io.*
const val COINS = "CoinDeposit.txt"
object FileAccess {

    const val COINS = "CoinDeposit.txt"
    const val PRODUCTS = "PRODUCTS.txt"


    fun readTxt(file : String) : ArrayList<String> {
        val br = BufferedReader(FileReader(file))
        var st = br.readLine()
        val text = ArrayList<String>()
        while (st != null) {
            text.add(st)
            st = br.readLine()
        }
        return text
    }

    fun writeTxt(file : String, text : ArrayList<Product>) {
        var textToPrint = ""
        for (i in 0 until text.size) {
            textToPrint += text[i].number.toString() + ';'
            textToPrint += text[i].name + ';'
            textToPrint += text[i].quantity.toString() + ';'
            textToPrint += text[i].price.toString() + "\n"
        }
        File(file).writeText(textToPrint)
    }



    fun writeTxtCoins(file: String, operation: Int, value: Int){
        var textToPrint = ""
        val array = readTxt(COINS)
        var res : Int = 0
        if(operation == 1) res = array[0].replace(";","" ).toInt() + value
        if(operation == 2) res= array[0].replace(";","" ).toInt() - value
        textToPrint += res.toString() + ";"
        File(file).writeText(textToPrint)
    }

}


fun main(){
    println(FileAccess.readTxt(FileAccess.COINS))
    FileAccess.writeTxtCoins(FileAccess.COINS, 1,1000)
    println(FileAccess.readTxt(FileAccess.COINS))

}
/*
object FileAccess{

    const val PRODUCTS = "C:\\Users\\bolta\\Desktop\\projeto_lic\\PRODUCTS.txt"

    fun readTxt(file: String): ArrayList<String>{
        val br = BufferedReader(FileReader(file))
        var st = br.readLine()
        val text = ArrayList<String>()
        while(st != null){
            text.add(st)
            st = br.readLine()
        }
        return text
    }

    fun writeTxt(file: String, text: ArrayList<String>) {
        File(file).writeText("")
        for(idx in text.indices){
            File(file).appendText(text[idx] + System.lineSeparator())
        }
    }


}

fun main(){
    println(FileAccess.readTxt(FileAccess.PRODUCTS))
}*/