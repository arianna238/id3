# Machine Learning – ID3 Decision Tree

This project was developed as part of the Artificial
Intelligence practical course at Trier University.

The objective was to implement the ID3 decision tree
algorithm in Java and explore how machine learning models
can be trained, evaluated and optimized.

We used the Austin Animal Center dataset to classify
animal shelter outcomes.

## Features

- CSV data import and preprocessing
- Handling of missing and inconsistent data
- Equal-width and equal-frequency discretization
- K-Means clustering
- ID3 decision tree implementation
- Entropy and Information Gain calculation
- 5-fold cross-validation
- Reduced Error Pruning
- XML export of decision trees

## Results

| Model | Accuracy | Decision Nodes |
|-------|----------|----------------|
| Without Pruning | 57.774% | 16 |
| With Pruning | 57.776% | 4 |

In our experiment, pruning reduced the number of decision
nodes by 75% while maintaining almost the same accuracy.

## Technologies

Java, Maven, Machine Learning, XML

## My Contribution

I was responsible for data preprocessing and implemented
most of the Java code for the ID3 project.

This project helped me understand how machine learning
algorithms work internally and how data quality influences
model performance.
