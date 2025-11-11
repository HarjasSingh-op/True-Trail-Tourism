import React from 'react'
import DefaultLayout from "../layout/DefaultLayout.jsx";
import {Link} from "react-router-dom";

export default function Home() {
    return (
        <DefaultLayout>
            <div className={"absolute z-2 top-[40%] left-[30%] text-white flex flex-col gap-4"}>
                <h1 className={"font-bold text-7xl text-[#8FC5E7] max-w-[400px]"}>HIKING WITH US</h1>
                <p className={"font-bold text-4xl"}>Find hidden paradise</p>
                <p className={"max-w-[400px]"}>
                    Lorem ipsum dolor sit amet consectetur. Diam placerat at suspendisse ornare sagittis quis enim diam
                    cursus. Platea blandit amet qeget.
                </p>
                <Link to={"/chat-bot"} className={"outline w-3/5 p-3 cursor-pointer text-center rounded-md hover:bg-gray-300"}>Try it out</Link>
            </div>
            <img src={"/hero.png"} alt={"hero"} className={"absolute bottom-0 left-0 w-full h-[90%] z-1"}/>
            <img src={"/v2.png"} alt={"vector2"} className={"absolute bottom-0 right-20 z-2 h-[90%]"}/>
            <img src={"/v1.png"} alt={"vector1"} className={"absolute bottom-0 right-0 z-2 h-[90%]"}/>
        </DefaultLayout>
    )
}

