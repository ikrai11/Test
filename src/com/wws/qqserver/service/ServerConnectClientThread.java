package com.wws.qqserver.service;

import com.wws.qqcommon.Message;
import com.wws.qqcommon.MessageType;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Iterator;
import java.util.Map;

/**
 * @author wws
 * @date 2023/1/17 15:00
 * @description 服务端和客户端保持通信的线程
 */
public class ServerConnectClientThread extends Thread{
    private Socket socket;
    private String userId;//连接到服务端的客户端的userid


    public ServerConnectClientThread(Socket socket, String userId) {
        this.socket = socket;
        this.userId = userId;
    }
    public Socket getSocket() {
        return socket;
    }

    @Override
    public void run() {//
        while (true){
            try {
                System.out.println("服务端和客户端 "+userId+" 保持通信，读取数据...");
                ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
                Message message=(Message) ois.readObject();
                //根据Message类型，做相应的业务
                if(message.getMesType().equals(MessageType.MESSAGE_GET_ONLINE_FRIEND)){
                    //客户端要显示在线用户列表
                    System.out.println(message.getSender()+ "要显示在线用户列表");
                    //获取当前服务端有哪些用户在线
                    String onlineUser = ManageClientThreads.getOnline();
                    //返回message
                    Message message2 = new Message();
                    message2.setMesType(MessageType.MESSAGE_RET_ONLINE_FRIEND);
                    message2.setContent(onlineUser);
                    message2.setGetter(message.getSender());
                    //发送给客户端
                    ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
                    oos.writeObject(message2);
                }else if(message.getMesType().equals(MessageType.MESSAGE_COMM_MES)){
                    ServerConnectClientThread serverConnectClientThread = ManageClientThreads.getServerConnectClientThread(message.getGetter());
                    ObjectOutputStream oos = new ObjectOutputStream(serverConnectClientThread.getSocket().getOutputStream());
                    oos.writeObject(message);
                } else if (message.getMesType().equals(MessageType.MESSAGE_TO_ALL_MES)) {
                    //群发消息
                    //遍历管理线程的集合，将消息发送给所有的线程
                    Map<String, ServerConnectClientThread> clientThreadsMap = ManageClientThreads.getClientThreadsMap();
                    //用迭代器
                    Iterator<Map.Entry<String, ServerConnectClientThread>> iterator = clientThreadsMap.entrySet().iterator();
                    while (iterator.hasNext()){
                        String onLineUserId=iterator.next().toString();
                        if (!onLineUserId.equals(message.getSender())){//不是发送者
                            ObjectOutputStream oos = new ObjectOutputStream(clientThreadsMap.get(onLineUserId).getSocket().getOutputStream());
                            oos.writeObject(message);
                        }
                    }
                } else if (message.getMesType().equals(MessageType.MESSAGE_EXIT)){
                    System.out.println(message.getSender()+"退出");
                    //从管理线程的集合中移除该线程
                    ManageClientThreads.removeClientThread(message.getSender());
                    //关闭socket
                    socket.close();
                    //退出线程
                    break;
                } else {
                    //普通消息
                    System.out.println("其它类型的message,暂时不处理");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }


}
