import React, { useState } from 'react';
import { Paper } from '@mui/material';
import { BsArrowLeftCircle, BsArrowRightCircle } from 'react-icons/bs'; // Importing arrow icons for navigation
import '../styles/components/FeatureCarousel.css';

function FeatureCarousel({ featureData }) {
    const [slideIndex, setSlideIndex] = useState(0);

    // Function to go to the next group of 3 cards
    const nextSlide = () => {
        setSlideIndex((prevIndex) => {
            const nextIndex = prevIndex + 3;
            if (nextIndex >= featureData.length) {
                return 0; // Reset to the first slide if we reach the end
            }
            return nextIndex;
        });
    };

    // Function to go to the previous group of 3 cards
    const prevSlide = () => {
        setSlideIndex((prevIndex) => {
            const prevIndexAdjusted = prevIndex - 3;
            if (prevIndexAdjusted < 0) {
                return Math.max(featureData.length - 3, 0); // Go to the last group
            }
            return prevIndexAdjusted;
        });
    };

    // Show 3 items at once in the carousel
    const visibleItems = featureData.slice(slideIndex, slideIndex + 3);

    return (
        <div className="carousel-wrapper" style={{
            display: 'flex', justifyContent: 'center', alignItems: 'center',
            width: '100%', margin: '40px auto', position: 'relative'  // Center horizontally, occupy full width
        }}>
            {/* Left Arrow */}
            <BsArrowLeftCircle
                onClick={prevSlide}
                className="feature-carousel-arrow"
                aria-label="Previous features"
            />

            {/* Carousel Items */}
            <div className="carousel-container">
                {visibleItems.map((item, i) => (
                    <Paper key={i} className="feature-carousel-card" elevation={2}>
                        <h2 >{item.title}</h2>
                        <p >{item.description}</p>
                        
                    </Paper>
                ))}
            </div>

            {/* Right Arrow */}
            <BsArrowRightCircle
                onClick={nextSlide}
                className="feature-carousel-arrow"
                aria-label="Next features"
            />
        </div>
    );
}

export default FeatureCarousel;
