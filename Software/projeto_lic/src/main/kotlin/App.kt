
import TUI.DIGIT
import TUI.withAvailableP
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


object App{

    val current = LocalDateTime.now()
    val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")
    val currentTime = current.format(formatter)

    fun executeApp(){
        init()
        while(true)
            runVendMachine()
    }

    fun setAddresses() {
        TUI.arrowsSetAddress()
        TUI.euroSetAddress()
    }

    fun runVendMachine(){
        val array = Products.fileToProductsList()
        setAddresses()
        startProgram(array)
        val x = runProgram(array)
        val product = Products.getProduct(x,array) ?: return
        if (x!=-1) TUI.buyproduct(product, array)
    }

    fun init() = TUI.init()

    fun startProgram(array:ArrayList<Product>){
        openingScreen()
        if (waitmode(array)==1) return
        TUI.writeFirstProduct(array)
    }

    fun waitmode(array: ArrayList<Product>):Int{
        while (true){
            if (KBD.getKey() == '#') return 0
            if (HAL.isBit(0x80)){
                Manutencao.maintenance(array)
                return 1}
        }
    }

    fun openingScreen(){
        TUI.clear()
        LCD.cursor(0,0)
        LCD.write("Vending Machine")
        LCD.cursor(1,0)
        LCD.write(currentTime)
    }

    fun runProgram(array:ArrayList<Product>) : Int {
        var sCount = 0
        var timePassed = false
        var selectMode = false
        val firstAvailN = array.withAvailableP().first().number
        DIGIT = firstAvailN
        var lastWrittenNum = DIGIT
        while (true) {
            val number = TUI.read_number_TUI(array)
            if (number==-1&&timePassed) return -1
            timePassed = number==-1
            if (number==-2) sCount+=1
            if (number==-3) return lastWrittenNum
            selectMode = sCount==1
            if (number==-2&&lastWrittenNum!in array.map{it.number}) lastWrittenNum=firstAvailN
            lastWrittenNum = TUI.selectAndWriteProduct(number,lastWrittenNum,selectMode,array)?:lastWrittenNum
            if (sCount==2) sCount = 0
        }

    }
}

fun main(){

    App.executeApp()


}