import HAL.clrBits
import HAL.setBits
import HAL.writeBits
import isel.leic.utils.Time

object LCD { // Escreve no LCD usando a interface a 4 bits.
    private const val LINES = 2  // Dimensão do display.
    private const val COLS = 16 // Dimensão do display.
    val arr = arrayOf(0x28, 0x08, 0x01, 0x06, 0x0f)
    const val RS = 0x10
    const val ENABLE = 0x20
    const val nibble = 's'

    // Escreve um nibble de comando/dados no LCD
    fun writeNibble(option: Char, rs: Boolean, data: Int){
        if(option == 'p') writeNibbleParallel(rs, data)
        if(option == 's') writeNibbleSerie(rs, data)
    }

    fun writeNibbleSerie(rs: Boolean, data: Int){
        val rs_value = if(rs)1 else 0
        SerialEmitter.send(SerialEmitter.Destination.LCD, data shl(1) or rs_value)
    }

    // Escreve um nibble de comando/dados no LCD
    fun writeNibbleParallel(rs: Boolean, data: Int) {
        if (rs) {
            setBits(RS)
            setBits(ENABLE)
            writeBits(0x0f,data)
            clrBits(ENABLE)
        } else {
            clrBits(RS)
            setBits(ENABLE)
            writeBits(0x0f,data)
            clrBits(ENABLE)
        }
    }

    // Escreve um byte de comando/dados no LCD
    fun writeByte(rs: Boolean, data: Int) {
        writeNibble(nibble,rs, data shr 4)
        writeNibble(nibble,rs, data)
    }


    // Escreve um comando no LCD
    fun writeCMD(data: Int) = writeByte(false, data)


    // Escreve um dado no LCD
    fun writeDATA(data: Int) = writeByte(true, data)

    // Envia a sequência de iniciação para comunicação a 4 bits.
    fun init() {
        Time.sleep(15)
        writeNibble(nibble,false,0x3)
        Time.sleep(5)
        writeNibble(nibble,false,0x3)
        Time.sleep(1)
        writeNibble(nibble,false,0x3)
        writeNibble(nibble,false, 0x02)
        arr.forEach { writeByte(false, it) }
    }

    // Escreve um caráter na posição corrente.
    fun write(c: Char) = writeDATA(c.code)


    // Escreve uma string na posição corrente.
    fun write(text: String) = text.forEach { write(it) }


    // Envia comando para posicionar cursor (‘line’:0..LINES-1 , ‘column’:0..COLS-1)
    fun cursor(line: Int, column: Int) = if(line==0) writeCMD(0x80+column) else writeCMD(0xC0+column)

    // Envia comando para limpar o ecrã e posicionar o cursor em (0,0)
    fun clear() = writeCMD(0x01)
}


    fun main(args: Array<String>) {
    HAL.init()
    SerialEmitter.init()
    LCD.init()
    LCD.cursor(0, 2)
    LCD.write("Hello World")
}
