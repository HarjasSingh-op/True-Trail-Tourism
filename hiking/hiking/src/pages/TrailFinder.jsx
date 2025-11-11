import React, { useState, useEffect } from "react";

export default function TrailFinder() {
    const [response, setResponse] = useState("");
    const [fullResponse, setFullResponse] = useState("");
    const [loading, setLoading] = useState(false);

    const handleClick = async () => {
        setLoading(true);
        setResponse("");
        setFullResponse("");

        const hardcodedData = {
            fullName: "Ibrahim",
            age: "20",
            hikingDate: "2025-11-15",
            preferredTime: "09:00",
            fitnessLevel: "GOOD",
            difficultyPreference: "MODERATE",
            trailType: "LOOP",
            terrainType: "MIXED",
            weatherTolerance: "COLD_SENSITIVE",
            sceneryPreferences: ["LAKE_RIVER", "FOREST"],
            groupSize: "TWO",
            hikingWithChildren: false,
            hikingWithPets: true,
        };

        try {
            const res = await fetch("http://localhost:8080/api/trail-helper", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(hardcodedData),
            });

            if (!res.ok) throw new Error(`HTTP ${res.status}`);
            const data = await res.json();
            const aiText = data.answer || "No response from AI.";
            setFullResponse(aiText);
        } catch (err) {
            console.error("API Error:", err);
            setFullResponse("⚠️ Failed to contact the AI service.");
        } finally {
            setLoading(false);
        }
    };

    // Typing effect
    useEffect(() => {
        if (!fullResponse) return;
        let index = 0;
        const timer = setInterval(() => {
            setResponse((prev) => prev + fullResponse.charAt(index));
            index++;
            if (index >= fullResponse.length) clearInterval(timer);
        }, 15);
        return () => clearInterval(timer);
    }, [fullResponse]);

    return (
        <div className="flex flex-col items-center justify-start min-h-screen bg-gradient-to-br from-blue-50 to-green-50 px-4 py-8 overflow-y-auto">
            <div className="bg-white rounded-2xl shadow-xl p-8 max-w-2xl w-full mb-10">
                <h1 className="text-3xl font-bold text-center text-green-700 mb-6">
                    TrueTrailTourism AI Demo
                </h1>
                <p className="text-center text-gray-600 mb-8">
                    Click below to get satellite-assisted hiking trail recommendations for
                    Ibrahim.
                </p>
                <img src={"/fake_api.png"} alt={"fake"} className={"w-[300px] h-[300px]"}/>

                <div className="flex justify-center mb-6">
                    <button
                        onClick={handleClick}
                        disabled={loading}
                        className={`px-6 py-3 text-white font-semibold rounded-lg shadow-md transition-all duration-300 ${
                            loading
                                ? "bg-gray-400 cursor-not-allowed"
                                : "bg-green-600 hover:bg-green-700"
                        }`}
                    >
                        {loading ? (
                            <span className="flex items-center gap-2">
                <svg
                    className="animate-spin h-5 w-5 text-white"
                    xmlns="http://www.w3.org/2000/svg"
                    fill="none"
                    viewBox="0 0 24 24"
                >
                  <circle
                      className="opacity-25"
                      cx="12"
                      cy="12"
                      r="10"
                      stroke="currentColor"
                      strokeWidth="4"
                  ></circle>
                  <path
                      className="opacity-75"
                      fill="currentColor"
                      d="M4 12a8 8 0 018-8v8H4z"
                  ></path>
                </svg>
                Analyzing Trails...
              </span>
                        ) : (
                            "Generate Recommendation"
                        )}
                    </button>
                </div>

                {/* Typing animation box */}
                <div className="p-4 bg-gray-100 border border-gray-200 rounded-lg min-h-[200px] whitespace-pre-wrap font-medium text-gray-800 max-h-[70vh] overflow-y-auto">
                    {response ? (
                        response
                    ) : loading ? (
                        <p className="text-gray-500 italic">Contacting satellites...</p>
                    ) : (
                        <p className="text-gray-400 italic text-center">
                            Click the button to generate suggestions.
                        </p>
                    )}
                </div>
            </div>
        </div>
    );
}