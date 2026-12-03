import React, { useEffect, useState } from 'react';
import { IconButton, Paper } from '@mui/material';
import { BsArrowLeftCircle, BsArrowRightCircle } from 'react-icons/bs'; // Importing arrow icons for navigation
import '../styles/components/FeatureCarousel.css';

function FeatureCarousel({ featureData }) {
    const [slideIndex, setSlideIndex] = useState(0);
    const [cardsPerPage, setCardsPerPage] = useState(() => window.matchMedia('(max-width: 600px)').matches ? 1 : window.matchMedia('(max-width: 900px)').matches ? 2 : 3);

    useEffect(() => {
        const updateCardsPerPage = () => setCardsPerPage(window.matchMedia('(max-width: 600px)').matches ? 1 : window.matchMedia('(max-width: 900px)').matches ? 2 : 3);
        window.addEventListener('resize', updateCardsPerPage);
        return () => window.removeEventListener('resize', updateCardsPerPage);
    }, []);

    useEffect(() => {
        setSlideIndex(index => Math.min(Math.floor(index / cardsPerPage) * cardsPerPage, Math.max(featureData.length - cardsPerPage, 0)));
    }, [cardsPerPage, featureData.length]);

    // Move through every feature without skipping cards at narrow widths.
    const nextSlide = () => {
        setSlideIndex((prevIndex) => {
            const nextIndex = prevIndex + cardsPerPage;
            if (nextIndex >= featureData.length) {
                return 0; // Reset to the first slide if we reach the end
            }
            return nextIndex;
        });
    };

    // Return to the previous responsive group.
    const prevSlide = () => {
        setSlideIndex((prevIndex) => {
            const prevIndexAdjusted = prevIndex - cardsPerPage;
            if (prevIndexAdjusted < 0) {
                return Math.max(featureData.length - cardsPerPage, 0); // Go to the last group
            }
            return prevIndexAdjusted;
        });
    };

    // Show a responsive number of items at once.
    const visibleItems = featureData.slice(slideIndex, slideIndex + cardsPerPage);

    return (
        <div className="carousel-wrapper" style={{
            display: 'flex', justifyContent: 'center', alignItems: 'center',
            width: '100%', margin: '40px auto', position: 'relative'  // Center horizontally, occupy full width
        }}>
            {/* Left Arrow */}
            <IconButton onClick={prevSlide} className="feature-carousel-arrow" aria-label="Previous features">
                <BsArrowLeftCircle />
            </IconButton>

            {/* Carousel Items */}
            <div className="carousel-container">
                {visibleItems.map(item => (
                    <Paper key={item.title} className="feature-carousel-card" elevation={2}>
                        <h2 >{item.title}</h2>
                        <p >{item.description}</p>
                        
                    </Paper>
                ))}
            </div>

            {/* Right Arrow */}
            <IconButton onClick={nextSlide} className="feature-carousel-arrow" aria-label="Next features">
                <BsArrowRightCircle />
            </IconButton>
        </div>
    );
}

export default FeatureCarousel;
