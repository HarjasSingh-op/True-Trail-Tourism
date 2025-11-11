import {useRef, useState} from "react";
import {motion} from "framer-motion";
import { Link } from "react-router-dom";

const variants = {
    initial: {
        y: -50,
        opacity: 0
    },
    animate: {
        y: 0,
        opacity: 1,
        transition: {
            duration: 1.6,
            type: "spring",
        }
    }
}

export default function NavBar() {
    return <>
        <SlideTabs/>
    </>
}

function SlideTabs() {
    const [position, setPosition] = useState({
        left: 0, width: 0, opacity: 0
    });


    return <motion.ul variants={variants}
                      initial={"initial"}
                      animate={"animate"}
                      onMouseLeave={() => {
                          setPosition((pv) => ({
                              ...pv,
                              opacity: 0
                          }));
                      }}
                      className={"relative mx-auto flex w-fit rounded-full border-2 border-black bg-white p-1"}
    >
        <Tab setPosition={setPosition} to={"/"}>
            Home
        </Tab>
        <Tab setPosition={setPosition} to={"/chat-bot"}>
            Chat
        </Tab>
        <Tab setPosition={setPosition}>
            <span>Features</span>
        </Tab>
        <Cursor position={position}/>

    </motion.ul>
}

function Tab({children, setPosition, to = "#", onClick = null}) {
    const ref = useRef(null);
    return <Link to={to} ref={ref} onClick={onClick} onMouseEnter={() => {
        if (!ref?.current) return;

        const {width} = ref.current.getBoundingClientRect();

        setPosition({
            left: ref.current.offsetLeft, width, opacity: 1
        })
    }}
                 className={"relative z-10 block cursor-pointer px-3 py-1.5 text-xs uppercase text-white mix-blend-difference md:px-5 md:py-3 md:text-base"}
    >
        {children}
    </Link>
}

function Cursor({position}) {
    return <motion.li
        animate={{
            ...position,
        }}
        className={"absolute z-0 h-7 rounded-full bg-black md:h-12"}
    />

}
