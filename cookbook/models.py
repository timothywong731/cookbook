from __future__ import annotations

from typing import Optional
from pydantic import BaseModel, Field, computed_field


class Ingredient(BaseModel):
    """Structured ingredient information."""

    name: str = Field(..., description="The name of the ingredient, e.g., 'Flour'")
    amount: Optional[str] = Field(None, description="The quantity of the ingredient, e.g., '200' or '1/2'")
    unit: Optional[str] = Field(None, description="The unit of measurement, e.g., 'g', 'cup', 'tbsp'")
    note: Optional[str] = Field(None, description="Additional notes, e.g., 'sifted', 'room temperature'")

    def __str__(self) -> str:
        """Return a string representation of the ingredient."""
        parts = []
        if self.amount:
            parts.append(str(self.amount))
        if self.unit:
            parts.append(self.unit)
        parts.append(self.name)
        if self.note:
            parts.append(f"({self.note})")
        return " ".join(parts)


class Recipe(BaseModel):
    """Structured recipe data extracted from a photo.

    Attributes:
        dish_name: Name of the dish.
        description: A short, appetizing description or subtitle for the dish.
        ingredients: List of structured ingredients.
        cooking_steps: Ordered cooking steps.
        preparation_time: Preparation time with units (e.g., '15 min').
        cooking_time: Cooking time with units (e.g., '30 min').
        servings: Number of servings (e.g., '2').
        difficulty: The complexity of the recipe (Easy, Medium, Hard).
        cuisine: The origin or style of the dish (e.g., 'Italian', 'Szechuan').
        tips: Optional cooking tips or notes.
        source_photo: The original filename of the photo.
    """

    # Core recipe fields
    dish_name: str = Field(..., description="Name of the dish")
    description: str = Field(
        "", description="A short, appetizing description or subtitle for the dish"
    )
    ingredients: list[Ingredient] = Field(
        default_factory=list, description="Structured list of ingredients"
    )
    cooking_steps: list[str] = Field(
        default_factory=list, description="Ordered cooking steps"
    )
    preparation_time: str = Field(
        "", description="Preparation time including units, e.g., '15 min'"
    )
    cooking_time: str = Field(
        "", description="Cooking time including units, e.g., '30 min'"
    )
    servings: str = Field(
        "", description="Number of servings, e.g., '2'"
    )
    
    # New categorization fields
    difficulty: Optional[str] = Field(
        None, description="Recipe difficulty level: Easy, Medium, or Hard"
    )
    cuisine: Optional[str] = Field(
        None, description="Cuisine type, e.g., 'French', 'Homemade', 'Fusion'"
    )
    
    tips: list[str] = Field(default_factory=list, description="Optional cooking tips or notes")
    source_photo: str = Field(
        "", description="The filename of the source photo used for extraction"
    )

    @computed_field
    @property
    def total_time(self) -> str:
        """Combine preparation and cooking time for quick reference."""
        if self.preparation_time and self.cooking_time:
            return f"{self.preparation_time} prep + {self.cooking_time} cook"
        return self.preparation_time or self.cooking_time or "N/A"
