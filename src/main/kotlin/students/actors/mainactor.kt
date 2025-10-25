package students.actors

import akka.actor.typed.ActorRef
import akka.actor.typed.Behavior
import akka.actor.typed.javadsl.Behaviors
import students.commands.studentaccountactor
import students.studentaccountstate

object mainactor {
    var studentaccountlist = mutableMapOf<String, ActorRef<studentaccountactor.studentaccountcommand>>()
    fun create(): Behavior<studentaccountactor.studentaccountcommand> = Behaviors.setup { context ->
        Behaviors.receiveMessage { msg ->
            when(msg){
                is studentaccountactor.createstudentaccount -> {
                    val check = studentaccountlist[msg.studentid]
                    if(check!=null){
                        msg.mainaccountactor.tell(studentaccountactor.createstudentaccountresponse("There is a user by this studentid"))
                    }else{
                        val account = context.spawn(
                            studentaccountactor.create(),
                            "student-${msg.studentid}"
                        )
                        addstudentaccount(account,msg.studentid)
                        account.tell(
                            studentaccountactor.createstudentaccount(
                                msg.studentid,
                                msg.initial_amount,
                                msg.mainaccountactor
                            )
                        )
                    }
                    Behaviors.same()
                }
                is studentaccountactor.updatestudentaccount ->{
                    val check = studentaccountlist[msg.studentid]
                    if(check!=null){
                        msg.mainaccountactor.tell(studentaccountactor.updatestudentaccountresponse(studentaccountstate.empty(), "There was no account for the student provided"))
                    }else{
                        val account = context.spawn(
                            studentaccountactor.create(),
                            "student-${msg.studentid}"
                        )
                        account.tell(
                            studentaccountactor.updatestudentaccount(
                                msg.studentid,
                                msg.amount,
                                msg.mainaccountactor
                            )
                        )
                    }
                    Behaviors.same()
                }
                is studentaccountactor.getstudentaccount ->{
                    val check = studentaccountlist[msg.studentid]
                    if(check!=null){
                        msg.mainaccountactor.tell(studentaccountactor.getstudentaccountresponse(studentaccountstate.empty(), "There was no account for the student provided"))
                    }else{
                        val account = context.spawn(
                            studentaccountactor.create(),
                            "student-${msg.studentid}"
                        )
                        account.tell(
                            studentaccountactor.getstudentaccount(
                                msg.studentid,
                                msg.mainaccountactor
                            )
                        )
                    }
                    Behaviors.same()
                }
            }
        }
    }
    private fun addstudentaccount(value : ActorRef<studentaccountactor.studentaccountcommand>, owner:String){
        studentaccountlist.put(owner,value)
    }
}