import isel.leic.utils.Time
import java.awt.Cursor
import Products.getProductIdx

object TUI {
    val arrows = listOf(0x04,0xE,0x1F,0x04,0x04,0x1F,0x0E,0x4)
    val euro = listOf(0x06,0x09,0x1C,0x08,0x1C,0x09,0x06,0x00)

    var DIGIT:Int = 1

    const val NUMBEROFLCDCOLUMNS = 16

    fun clear() = LCD.clear()

    fun write(text: String , line : Int , column :Int) { LCD.cursor(line, column)
                                              LCD.write(text)
    }

    fun init(){
           HAL.init()
           SerialEmitter.init()
           LCD.init()
           KBD.init()
           LCD.clear()

       }

    fun read_number_TUI(array:ArrayList<Product>) : Int {
        if (DIGIT>=10) DIGIT=0

        val key = KBD.waitKey(5000)
        if (key== '#') return -3
        if (key=='*') return -2
        if (key==KBD.NONE.toChar()) return -1
        val validNumber = (DIGIT * 10) + (key - '0') in array.map{it.number}

        DIGIT = if (validNumber) (DIGIT * 10) + (key - '0') else key - '0'
        return DIGIT
    }

    fun writeCentered(string:String,line:Int) = write(string, line, centerName(string))

    fun takesTime(time:Int){
        val times = Time.getTimeInMillis() + time
        while (Time.getTimeInMillis() < times){
            if (KBD.getKey()=='#') break
        }
    }

    fun selectAndWriteProduct(number:Int, lastWN: Int, selMode:Boolean,array:ArrayList<Product>):Int?{
        val validProduct = number >=0 && !selMode|| number >=0 && selMode && number in listOf(2,8)
        val changeMode = number==-2
        if (validProduct || changeMode) {
            clear()
            return when {
                selMode && !changeMode -> {
                    val selectedP=selection(number, lastWN,array)
                    selectedP.write(number,true)
                    selectedP?.number
                }
                !selMode && !changeMode -> {
                    Products.getProduct(number,array).write(number,false)
                    number
                }
                else -> {
                    Products.getProduct(lastWN,array).write(lastWN,selMode)
                    lastWN
                }
            }
        }
        return null
    }

    fun ArrayList<Product>.withAvailableP() = filter{it.quantity>0}

    fun writeFirstProduct(array:ArrayList<Product>) {
        val n = array.withAvailableP().first().number
        selectAndWriteProduct(n, n, false, array)
    }

    fun arrowsSetAddress() {
        LCD.writeCMD(0x40)
        for (i in arrows)
            LCD.writeDATA(i)
    }

    fun euroSetAddress() {
        LCD.writeCMD(0x48)
        for (i in euro)
            LCD.writeDATA(i)
    }

    fun drawArrows() {
        LCD.cursor(1,2)
        LCD.writeDATA(0x00)
    }

    fun drawEuroSign(line:Int,col:Int){
        LCD.cursor(line,col)
        LCD.writeDATA(0x01)
}

    fun Product?.write(pNumber:Int,mode:Boolean){

        if (mode) drawArrows()
        drawEuroSign(1,9)

        if (this==null){
            LCD.cursor(0,3)
            write("Product $pNumber",0,3)
            writeCentered("Not Available",1)
        } else {
            val preco = if (price > 10) price/10.toDouble()  else price/10.toDouble()
            LCD.cursor(1, 0)
            write(if (number<10)"0$number" else "$number", 1, 0)
            writeCentered(name, 0)
            write("$preco", 1, 6)
            write("#"+if (quantity<10)"0$quantity" else "$quantity", 1, 13)
        }
    }

    fun centerName(name:String) = NUMBEROFLCDCOLUMNS/2 - name.length/2

    fun buyproduct (product: Product, array: ArrayList<Product>){
        LCD.clear()
        if (product.quantity <= 0) return
        writeCentered(product.name, 0)
        writeCentered("${product.price/10.toDouble()} ", 1)
        drawEuroSign(1,9)
        CoinAcceptor.payment(product,array)
    }

    fun selection(n:Int,lastWN:Int,array:ArrayList<Product>):Product? {
        val idx = getProductIdx(lastWN, array)
        val down = if (idx-1<0)  array[array.size-1].number else  array[idx-1].number
        val up = if (idx+1>array.size-1) array[0].number else  array[idx+1].number
        val product = when (n) {
            2 -> Products.getProduct(down,array)
            8 -> Products.getProduct(up,array)
            else -> Products.getProduct(lastWN,array)
        }
        return product
    }

    fun read_number_2(digits:Int) : Int {
        var i = 0
        var number = 0
        while (i != digits) {
            val key = KBD.waitKey(5000)
            if (key != KBD.NONE.toChar()) {
                number = (number * 10) + (key - '0')
            } else return -1
            i++
        }
        return number
    }

}

fun main(){
    TUI.init()
    //println(TUI.read_number_TUI())

}


















