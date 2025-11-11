import React from 'react'
import { Routes, Route} from "react-router-dom";
import Home from "../pages/Home.jsx";
import ChatBot from "../pages/ChatBot.jsx";

export default function Router() {
    return (
        <Routes>
            <Route path={"/"} element={<Home/>}/>

            <Route path={"/chat-bot"} element={<ChatBot/>}/>
        </Routes>
    )
}
