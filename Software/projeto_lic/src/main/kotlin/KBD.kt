
import HAL.isBit
import HAL.readBits
import KBD.getKey
import isel.leic.utils.Time


object KBD { // Ler teclas. Métodos retornam ‘0’..’9’,’#’,’*’ ou NONE.
    const val NONE = 0;
   // val KEYS = arrayOf(0x07, 0x00, 0x04, 0x08, 0x01, 0x05, 0x09, 0x02, 0x06, 0x0A, 0x0B, 0x03\)
    val KEYS = arrayOf('1', '4', '7', '*', '2', '5', '8', '0', '3', '6', '9', '#')
    val ACK = 0x80 //outport
    val DVAL = 0x40 //inport
    // Inicia a classe
    fun init() {
        fun init() = HAL.clrBits(ACK)
    }

    // Retorna de imediato a tecla premida ou NONE se não há tecla premida.
    fun getKey(): Char {
        if(!isBit(DVAL)) return NONE.toChar()
        else {
            val res = KEYS[readBits(0x0F)]
            HAL.setBits(ACK)
            while(isBit(DVAL))continue
            HAL.clrBits(ACK)
            return res
            }
        }


    // Retorna quando a tecla for premida ou NONE após decorrido ‘timeout’ milisegundos.
    fun waitKey(timeout: Long): Char {
        val time = Time.getTimeInMillis() + timeout
        var key = NONE.toChar()
        while (Time.getTimeInMillis() < time){
            key = getKey()
            if (key != NONE.toChar()) break
        }
        return key
    }

}
fun main(args: Array<String>) {
HAL.init()
    KBD.init()
    while(true){
        println(getKey())
        Time.sleep(1000)
    }
}
