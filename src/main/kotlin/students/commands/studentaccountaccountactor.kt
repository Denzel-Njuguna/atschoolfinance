package students.commands

import akka.actor.typed.ActorRef
import akka.actor.typed.Behavior
import akka.actor.typed.javadsl.Behaviors
import students.studentaccountstate
import java.math.BigDecimal
/*
* this is the actor for every individual student account
* POSSIBLE ACTIONS INCLUDE:
* creating an account
* updating(paying student school fees,add to school fees amount)
* getting student account details (like amount paid
* */

object studentaccountactor {
        sealed interface studentaccountcommand
        data class createstudentaccount(val studentid:String, val initial_amount: BigDecimal?,val mainaccountactor: ActorRef<studentaccountresponses>):studentaccountcommand
        data class updatestudentaccount(val studentid:String, val amount: BigDecimal,val mainaccountactor: ActorRef<studentaccountresponses>):studentaccountcommand
        data class getstudentaccount(val studentid: String,val mainaccountactor: ActorRef<studentaccountresponses>): studentaccountcommand
//    data class semesterfeeset(val studentid: String, val amount: BigDecimal. val replyto: ActorRef<schoolfeeamountsetresponse>):studentaccount

        sealed interface studentaccountevents
        data class studentaccountcreate(val id: String, val initial_amount: BigDecimal?): studentaccountevents
        data class schoolfeespaid(val id:String, val amount: BigDecimal): studentaccountevents
        data class schoolfeesset(val id:String, val amount: BigDecimal): studentaccountevents

        sealed interface studentaccountresponses
        data class createstudentaccountresponse(val message:String,): studentaccountresponses
        data class updatestudentaccountresponse(val  accountdetails: studentaccountstate?,val message: String): studentaccountresponses
        data class getstudentaccountresponse(val studentaccount: studentaccountstate?, val message: String): studentaccountresponses
        data class schoolfeeamountsetresponse(val message: String,val check: Boolean)

    var state = studentaccountstate.empty()
    fun create(): Behavior<studentaccountcommand> = Behaviors.setup { context ->
        Behaviors.receiveMessage {msg->
            when (msg) {
                is createstudentaccount ->{
                    if (state.exists){
                        msg.mainaccountactor.tell(createstudentaccountresponse("account already exists"))
                    }else{
                        state = studentaccountstate(
                            accountid = msg.studentid,
                            accountamount = msg.initial_amount ?: BigDecimal.ZERO,
                            exists = true
                        )
                        msg.mainaccountactor.tell(createstudentaccountresponse("Account has been created"))

                    }
                    Behaviors.same()
                }

                is updatestudentaccount ->{
                    if (state.exists == false){
                        msg.mainaccountactor.tell(updatestudentaccountresponse(studentaccountstate.empty(), "This student's account was not found"))
                    }else{
                        msg.mainaccountactor.tell(updatestudentaccountresponse(state ,""))
                    }
                    Behaviors.same()
                }

                is getstudentaccount -> {
                    if(state.exists ==false){
                        msg.mainaccountactor.tell(getstudentaccountresponse(studentaccountstate.empty(), "This student's account was not found"))
                    }else{
                        msg.mainaccountactor.tell(getstudentaccountresponse(state, ""))
                    }
                    Behaviors.same()
                }
            }
        }
    }
}


