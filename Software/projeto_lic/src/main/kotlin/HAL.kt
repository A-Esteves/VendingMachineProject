
import HAL.init
import HAL.setBits
import HAL.writeBits
import isel.leic.UsbPort;


object HAL { // Virtualiza o acesso ao sistema UsbPort
    var out: Int = 0xFF
    // Inicia a classe
    fun init(){
        clrBits(0xFF)
    }
    fun Write(mask: Int){
        UsbPort.out(mask.inv())
    }

    fun Read() = (UsbPort.`in`()).inv()

    // Retorna true se o bit tiver o valor lógico ‘1’
    fun isBit(mask: Int): Boolean = readBits(mask) == mask


    // Retorna os valores dos bits representados por mask presentes no UsbPort
    fun readBits(mask: Int): Int = mask and Read()

    // Escreve nos bits representados por mask o valor de value
    fun writeBits(mask: Int, value: Int){
        val tmp = mask.inv() and out
        out = (value and mask) or tmp
        Write(out)
    }


    // Coloca os bits representados por mask no valor lógico ‘1’
    fun setBits(mask: Int) {
        out = mask or out
        Write(out)
    }

    // Coloca os bits representados por mask no valor lógico ‘0’
    fun clrBits(mask: Int) {
        out = mask.inv() and out
        Write(out)
    }
}

fun main(args: Array<String>) {
    init()
    //setBits(0x03)//00000010
    //setBits(0xF0)//11110010
    HAL.clrBits(0x02)
    //writeBits(0x0F, 3)//11110011
    //writeBits(0xf0, 0x55)//01010011
    //writeBits(0xff, 0xff)//11111111
}