package students

import java.math.BigDecimal

data class studentaccountstate (
    val accountid:String,
    val accountamount: BigDecimal,
    val exists: Boolean
){
    companion object{
        fun empty() = studentaccountstate("", BigDecimal.ZERO,false)
    }
}